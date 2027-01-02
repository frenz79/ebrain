package com.ebrain.core.builders;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.ebrain.core.configs.BrainConfig;
import com.ebrain.core.configs.ConnectivityConfig;
import com.ebrain.core.configs.ConnectivityConfig.TargetPredicate;
import com.ebrain.core.configs.HemisphereConfig;
import com.ebrain.core.configs.LayerConfig;
import com.ebrain.core.configs.SynapticPlasticityConfig;
import com.ebrain.core.configs.SynapticPlasticityConfig.ConductivityConfig;
import com.ebrain.core.configs.SynapticPlasticityConfig.ExcitatorySynapticPlasticityConfig;
import com.ebrain.core.configs.SynapticPlasticityConfig.InhibitorySynapticPlasticityConfig;
import com.ebrain.core.models.Brain;
import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Hemisphere;
import com.ebrain.core.models.Layer;
import com.ebrain.core.models.Synapses;
import com.ebrain.core.utils.FibonacciSphere;
import com.ebrain.core.utils.Maths;
import com.ebrain.core.utils.Point3f;

import it.unimi.dsi.fastutil.ints.Int2FloatMap.Entry;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;

public class BrainBuilder {

	final Logger logger = LogManager.getLogger(this.getClass());
	
	private final BrainConfig cfg;
	private final Random rnd;
	
	public BrainBuilder(BrainConfig cfg) {
		this.cfg = cfg;
		this.rnd = new Random(cfg.getRandomSeed());
	}

	public Brain build() {
		logger.info("Starting to build the eBrain");
		long buildStartTime = System.nanoTime();
		Brain brain = new Brain(cfg.getHemisphereCount());
				
		int neuronsCount = 0;
		
		logger.info("Building Hemispheres");
		for ( HemisphereConfig eCfg : cfg.getHemispheresConfigs() ) {
			Hemisphere e = buildHemisphere( eCfg, neuronsCount );
			neuronsCount += e.getNeuronsCount();
			brain.add( e );
		}
		
		logger.info("Building CorticalNeurons");
		CorticalNeuronsBuilder nBld = CorticalNeurons.newBuilder(neuronsCount);
		brain.setNeurons(nBld.build());
		CorticalNeurons neurons = brain.getNeurons();
		
		logger.info("Populating Hemispheres");
		neuronsCount = 0;
		long startTime = System.nanoTime();
		for ( Hemisphere e : brain.getHemispheres() ) {
			HemisphereConfig eCfg = e.getHemisphereConfig();
			for ( Layer l : e.getLayers()) {
				populate(eCfg, l, neurons, neuronsCount );
				l.setNeuronStartId(neuronsCount);
				l.initialize(brain.getNeurons(), eCfg.getCenter());
				neuronsCount += l.getNeuronsCount();
			}
		}
		long endTime = System.nanoTime();
		logger.info("Populated with:{} neurons in:{}ms", neuronsCount, TimeUnit.NANOSECONDS.toMillis(endTime-startTime));
		
		logger.info("Creating Intra-Hemisphere Synapses");	
		startTime = System.nanoTime();
		SynapseTempContainer intraSynapses = buildIntraSynapses( brain );
		endTime = System.nanoTime();
		logger.info("Created:{} Synapses in:{}ms", intraSynapses.counter(), TimeUnit.NANOSECONDS.toMillis(endTime-startTime));	
		
		logger.info("Merging and storing into Synapses SOA");
		int intraSynapsesCount = intraSynapses.counter();
		SynapsesBuilder synBld = Synapses.newBuilder(intraSynapsesCount, neurons);
		synBld = store(intraSynapses, synBld, brain);
		// Free-up some space
		intraSynapses.clear();
		
		logger.info("Creating Extra-Hemisphere Synapses");	
		startTime = System.nanoTime();
		SynapseTempContainer extraSynapses = buildExtraSynapses( brain );
		endTime = System.nanoTime();
		logger.info("Created:{} Synapses in:{}ms", extraSynapses.counter(), TimeUnit.NANOSECONDS.toMillis(endTime-startTime));
		
		logger.info("Merging and storing into Synapses SOA");
		int extraSynapsesCount = extraSynapses.counter();
		// Add the missing capacity
		synBld.ensureCapacity( intraSynapsesCount + extraSynapsesCount );
		synBld = store(extraSynapses, synBld, brain);
		// Free-up some space
		extraSynapses.clear();
		
		Synapses synapses = synBld.build();
		// Prepare for plasticity settings
		synapses.prepareForDynamicData();
		synapses.compact();
		
		logger.info("Setting synapses plasticity params");
		startTime = System.nanoTime();
		fillPlasticitySettings(brain, synapses);
		endTime = System.nanoTime();
		logger.info("Plasticity set for alla synapses in:{}ms", TimeUnit.NANOSECONDS.toMillis(endTime-startTime));
		
		brain.setSynapses(synapses);
		
		long buildEndTime = System.nanoTime();
		logger.info("eBrain built in {}ms", TimeUnit.NANOSECONDS.toMillis(buildEndTime-buildStartTime));
		return brain;
	}

	private void fillPlasticitySettings(Brain brain, Synapses synapses) {
		CorticalNeurons neurons = brain.getNeurons();
		SynapticPlasticityConfig[][] plasticityConfigs = new SynapticPlasticityConfig[brain.getHemispheresCount()][];
		
		for (Hemisphere e : brain.getHemispheres() ) {
			byte h = e.getHemisphereId();
			plasticityConfigs[h] = new SynapticPlasticityConfig[e.getLayersCount()];
			
			SynapticPlasticityConfig defaultSettings = brain.getHemisphere(h)
					.getHemisphereConfig()
					.getDefaultSynapticPlasticityConfig();
			
			for ( var l : e.getLayers() ) {
				SynapticPlasticityConfig layerSettings = brain.getHemisphere(h)
						.getHemisphereConfig()
						.getLayerConfig(l.getLayerId())
						.getSynapticPlasticityConfig();
				
				plasticityConfigs[h][l.getLayerId()] = merge( defaultSettings, layerSettings );
			}
		}
		
		for( int syn=0; syn<synapses.srcNeuronId.length; syn++ ) {
			int srcN = synapses.srcNeuronId[syn];
			byte hemisphereId = neurons.getHemisphereId(srcN);
			byte layerId = neurons.getLayerId(srcN);
			boolean inhibitory = neurons.isInhibitory(srcN);
				
			synapses.setPlasticityType(syn, !inhibitory);
					
			SynapticPlasticityConfig plasticityConfig = plasticityConfigs[hemisphereId][layerId];
			if (plasticityConfig==null) continue;
						
			synapses.eligibility[syn] = 0.0f;
			synapses.delayNanos[syn] = 0;
			
			synapses.baseSpeed[syn] = plasticityConfig.conductivity().BASE_SPEED;	
			synapses.myelinFactor[syn] = plasticityConfig.conductivity().INITIAL_MYELIN_FACTOR;
			
			if (inhibitory) {
				var synCfg = plasticityConfig.inhibitory();
				synapses.weight[syn] = synCfg.INITIAL_WEIGHT;
			} else {
				var synCfg = plasticityConfig.excitatory();				
				synapses.weight[syn] = synCfg.INITIAL_WEIGHT;
			}
		}
	}

	private SynapticPlasticityConfig merge(SynapticPlasticityConfig defaultSettings, SynapticPlasticityConfig layerSettings) {
		if (layerSettings==null && defaultSettings==null)
			return null;
		
		if (layerSettings==null)
			return defaultSettings;
		
		if (defaultSettings==null)
			return layerSettings;
				
		ExcitatorySynapticPlasticityConfig mergedEx = 
			defaultSettings.excitatory().overrideWith( layerSettings.excitatory() );
		
		InhibitorySynapticPlasticityConfig mergedIn = 
				defaultSettings.inhibitory().overrideWith( layerSettings.inhibitory() );
		
		ConductivityConfig mergedCond = 
				defaultSettings.conductivity().overrideWith( layerSettings.conductivity() );
		
		return new SynapticPlasticityConfig(mergedEx, mergedIn, mergedCond);
	}

	private SynapsesBuilder store(SynapseTempContainer container, SynapsesBuilder synBld, Brain brain) {
		CorticalNeurons neurons = brain.getNeurons();
		
		Int2FloatOpenHashMap[] byNeuron = container.synapseByNeuron();
		
		// Precompute for faster lookup
		float[][] nearDistanceThresholdMatrix = new float[brain.getHemispheresCount()][];
		for (Hemisphere e : brain.getHemispheres() ) {
			byte h = e.getHemisphereId();
			nearDistanceThresholdMatrix[h] = new float[e.getLayersCount()];
			for ( var l : e.getLayers() ) {
				nearDistanceThresholdMatrix[h][l.getLayerId()] 
					= (float)l.getSpatialHash().getCellSize();
			}
		}
				
		for(int srcN=0; srcN<byNeuron.length; srcN++) {
			var connections = byNeuron[srcN];
			if (connections==null) continue;
			
			for ( Entry entry : connections.int2FloatEntrySet() ) {
				int dstN = entry.getIntKey();
				float distance = entry.getFloatValue();
						
				byte dstHemisphere = neurons.getHemisphereId(dstN);
				byte dstLayer = neurons.getLayerId(dstN);
				float nearDistanceThreshold = nearDistanceThresholdMatrix[dstHemisphere][dstLayer];
				synBld.append(srcN, dstN, distance, nearDistanceThreshold).next();	
			}
			byNeuron[srcN]=null;
		}
		return synBld;
	}

	static final class SynapseTempContainer {
		private int counter;
		private Int2FloatOpenHashMap[] synapsesByNeuron;
		
		SynapseTempContainer(int totNeurons){
			this.synapsesByNeuron = new Int2FloatOpenHashMap[totNeurons];
		}
		
		boolean add(int srcN, int dstN, float distance) {
			var connections = synapsesByNeuron[srcN];
			if (connections==null) {
				connections = new Int2FloatOpenHashMap(256);
				synapsesByNeuron[srcN] = connections;
			}
			
			if (connections.containsKey(dstN)) return false;
			
			connections.put(dstN, distance);
			counter++;
			return true;
		}
		
		Int2FloatOpenHashMap[] synapseByNeuron(){
			return synapsesByNeuron;
		}
		
		public int counter() {
			return counter;
		}
		
		public void clear() {
			synapsesByNeuron = null;
			counter = 0;
		}	
	}
		
	private SynapseTempContainer buildExtraSynapses(Brain brain) {
		CorticalNeurons neurons = brain.getNeurons();
		SynapseTempContainer ret = new SynapseTempContainer(neurons.getTotalNeurons());
		
		for ( ConnectivityConfig c : cfg.getHemispheresConnectivityConfigs() ) {
			Hemisphere srcE = brain.getHemisphere( c.getSrcHemisphere() );
			Hemisphere dstE = brain.getHemisphere( c.getDstHemisphere() );
			
			Layer srcLayer = srcE.getLayer( c.getSrcLayer() );
			Layer dstLayer = dstE.getLayer( c.getDstLayer() );
			
			int startId = srcLayer.getNeuronStartId();
			int endId = startId + srcLayer.getNeuronsCount();
			for ( int srcN = startId; srcN<endId ; srcN++ ) {
				float xSrc = neurons.posX[srcN];
				float ySrc = neurons.posY[srcN];
				float zSrc = neurons.posZ[srcN];
				
				float searchDistance = getSearchDistance(c, srcLayer, dstLayer);
				
				int[] neighbors = dstLayer.getSpatialHash()
						.getNeighbors(xSrc, ySrc, zSrc, searchDistance);
				
				for (int neighbor=0; neighbor<neighbors.length; neighbor++) {
					int dstN = neighbors[neighbor];
					
					if (srcN==dstN) continue;
					if (!isValidNeuron(neurons, dstN, c.getTargetPredicate())) continue;
					
					float probability = getConnectionProbability(neurons, dstN, c);
					float xDst = neurons.posX[dstN];
					float yDst = neurons.posY[dstN];
					float zDst = neurons.posZ[dstN];

					float synapseLen = Maths.distance(xSrc, ySrc, zSrc, xDst, yDst, zDst);
					
					if ( synapseLen > searchDistance || rnd.nextFloat()>=probability) {
						continue;
					}					
					ret.add(srcN, dstN, synapseLen);
				}
			}
		}
		
		return ret;
	}
	
	private SynapseTempContainer buildIntraSynapses(Brain brain) {
		CorticalNeurons neurons = brain.getNeurons();
		SynapseTempContainer ret = new SynapseTempContainer(neurons.getTotalNeurons());
		
		for ( Hemisphere e : brain.getHemispheres() ) {
			final Point3f center = e.getHemisphereConfig().getCenter();
			
			for ( ConnectivityConfig c : e.getHemisphereConfig().getConnectivityConfigs() ) {
				Layer srcLayer = e.getLayer( c.getSrcLayer() );
				Layer dstLayer = e.getLayer( c.getDstLayer() );				
				final boolean sameLayer = srcLayer==dstLayer;
				
				int startId = srcLayer.getNeuronStartId();
				int endId = startId + srcLayer.getNeuronsCount();
				for ( int srcN = startId; srcN < endId; srcN++ ) {
					final float xSrc = neurons.posX[srcN];
					final float ySrc = neurons.posY[srcN];
					final float zSrc = neurons.posZ[srcN];
					
					float xSearch = xSrc;
					float ySearch = ySrc;
					float zSearch = zSrc;
					
					if (!sameLayer) {
						Point3f prj = projectNeuron(xSearch, ySearch, zSearch, center, dstLayer);
						xSearch = prj.x();
						ySearch = prj.y();
						zSearch = prj.z();
					}
					
					float searchDistance = getSearchDistance(c, srcLayer, dstLayer);
					
					int[] neighbors = dstLayer.getSpatialHash()
							.getNeighbors(xSearch, ySearch, zSearch, searchDistance);
					
					for (int neighbor=0; neighbor<neighbors.length; neighbor++) {
						int dstN = neighbors[neighbor];
						
						if (srcN==dstN) continue;
						if (!isValidNeuron(neurons, dstN, c.getTargetPredicate())) continue;
												
						float probability = getConnectionProbability(neurons, dstN, c);
						final float xDst = neurons.posX[dstN];
						final float yDst = neurons.posY[dstN];
						final float zDst = neurons.posZ[dstN];

						float selectionDistance = Maths.distance(xSearch, ySearch, zSearch, xDst, yDst, zDst);
						float synapseLen = (sameLayer)
							? selectionDistance 
							: Maths.distance(xSrc, ySrc, zSrc, xDst, yDst, zDst);
						
						if ( selectionDistance > searchDistance || rnd.nextFloat()>=probability) {
							continue;
						}
						ret.add(srcN, dstN, synapseLen);
					}
				}
			}			
		}
		return ret;
	}

	private float getConnectionProbability(CorticalNeurons neurons, int dstN,ConnectivityConfig c ){
		float probability = c.getConnectivityFactor();
		
		if (c.getTargetPredicate()==TargetPredicate.MIXED && neurons.isInhibitory(dstN)) {
			probability *= c.getInhibitoryTargetFactor();
		}
		return probability;
	}
	
	private boolean isValidNeuron(CorticalNeurons neurons, int dstN, TargetPredicate tp) {
		boolean isInhibitory = neurons.isInhibitory(dstN);
		
		if ((tp==TargetPredicate.ONLY_EXCITATORY && isInhibitory)
			|| (tp==TargetPredicate.ONLY_INHIBITOR && !isInhibitory)){
			return false;
		}
		return true;
	}		
	
	private float getSearchDistance(ConnectivityConfig c, Layer srcLayer, Layer dstLayer) {
		float searchDistance = 0.0f;
		
		switch(c.getDistanceRule()) {
		case ABSOLUTE_VALUE:
			searchDistance = c.getConnectivityDistance();
			break;
		case PERC_OF_DST_LAYER_RADIUS:
			searchDistance = c.getConnectivityDistance() * dstLayer.getLayerConfig().getRadius();
			break;
		case PERC_OF_SRC_LAYER_RADIUS:
			searchDistance = c.getConnectivityDistance() * srcLayer.getLayerConfig().getRadius();
			break;
		default:
			break;							
		}
		return searchDistance;
	}
	
	private Point3f projectNeuron(float xDst, float yDst, float zDst, Point3f center, Layer dstLayer) {
		double dx = (double)xDst - center.x();
		double dy = (double)yDst - center.y();
		double dz = (double)zDst - center.z();
		double len = Maths.sqrt(dx*dx + dy*dy + dz*dz);

		if (len==0)
			throw new IllegalArgumentException("Cannot project neuron to the center");

		double scale = dstLayer.getLayerConfig().getRadius() / len;

		return new Point3f(
			(float)(center.x() + dx * scale),
			(float)(center.y() + dy * scale),
			(float)(center.z() + dz * scale));
	}

	private Hemisphere buildHemisphere( HemisphereConfig eCfg, int neuronsIdStart ) {
		Hemisphere he = new Hemisphere(eCfg);
		he.setNeuronStartId(neuronsIdStart);
		
		int layerNeuronsIdStart = neuronsIdStart;
		for ( LayerConfig lCfg : eCfg.getLayersConfigs() ) {
			he.add( buildLayer( lCfg, layerNeuronsIdStart ) );
			layerNeuronsIdStart += lCfg.getNeurons();
		}
		
		return he;
	}

	private Layer buildLayer(LayerConfig lCfg, int neuronsIdStart) {
		Layer l = new Layer(lCfg);
		
		return l;
	}
	
	private void populate(HemisphereConfig eCgf, Layer l, CorticalNeurons neurons, int neuronsIdStart) {
		logger.info("populating layer:{} hemisphere:{}", l.getLayerId(), eCgf.getId());
		int n = l.getLayerConfig().getNeurons();
		FibonacciSphere sp = new FibonacciSphere(n, l.getLayerConfig().getRadius());
		for (int i=0; i<n ;i++) {
			int neuronId = neuronsIdStart+i;
			
			Point3f position = sp.getPosition(i);
			neurons.setPosition(neuronId, position.translate(eCgf.getCenter()) );
			neurons.setLayerId(neuronId, l.getLayerId());
			neurons.setHemisphereId(neuronId, eCgf.getId());
			
			if (rnd.nextFloat(0.0f, 1.0f)<=l.getLayerConfig().getInhibitorFreq()) {
				neurons.setInhibitory(neuronId);
			}					
		}
		logger.info("generated:{} neurons", n);
	}

}
