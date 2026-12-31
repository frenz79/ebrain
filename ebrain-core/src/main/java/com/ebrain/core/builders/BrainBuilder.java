package com.ebrain.core.builders;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.ebrain.core.configs.BrainConfig;
import com.ebrain.core.configs.ConnectivityConfig;
import com.ebrain.core.configs.ConnectivityConfig.TargetPredicate;
import com.ebrain.core.configs.HemisphereConfig;
import com.ebrain.core.configs.LayerConfig;
import com.ebrain.core.models.Brain;
import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Hemisphere;
import com.ebrain.core.models.Layer;
import com.ebrain.core.utils.FibonacciSphere;
import com.ebrain.core.utils.Maths;
import com.ebrain.core.utils.Point3f;

public class BrainBuilder {

	final Logger logger = LogManager.getLogger(this.getClass());
	
	private final BrainConfig cfg;
	private final Random rnd = new Random(System.nanoTime());
	
	public BrainBuilder(BrainConfig cfg) {
		this.cfg = cfg;
	}

	public Brain build() {
		logger.info("Starting to build the eBrain");
		Brain brain = new Brain();
				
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
		
		logger.info("Populating Hemispheres");
		neuronsCount = 0;
		for ( Hemisphere e : brain.getHemispheres() ) {
			for ( Layer l : e.getLayers()) {
				populate(e.getHemisphereConfig(), l, brain.getNeurons(), neuronsCount );
				l.setNeuronStartId(neuronsCount);
				l.initialize(brain.getNeurons(), e.getHemisphereConfig().getCenter());
				neuronsCount += l.getNeuronsCount();
			}
		}
		
		logger.info("Creating Synapses");
		buildSynapses( brain );
		
		logger.info("eBrain built!");
		return brain;
	}

	static record Synapse (int dstNeuron, float distance) {

		@Override
		public int hashCode() {
			return dstNeuron;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			Synapse other = (Synapse) obj;
			return dstNeuron == other.dstNeuron;
		}/**/}
	
	private void buildSynapses(Brain brain) {
		CorticalNeurons neurons = brain.getNeurons();
		
		// Temporary local collection
		Map<Integer,Set<Synapse>> synapses = new HashMap<>();
		
		// SynapsesBuilder synBld = Synapses.newBuilder(neuronsCount, neuronsCount, brain.getNeurons());
		for ( Hemisphere e : brain.getHemispheres() ) {
			for ( ConnectivityConfig c : e.getHemisphereConfig().getConnectivityConfigs() ) {
				Layer srcLayer = e.getLayer( c.getSrcLayer() );
				Layer dstLayer = e.getLayer( c.getDstLayer() );
				
				int startId = srcLayer.getNeuronStartId();
				
				for ( int srcN = startId; srcN < startId + srcLayer.getNeuronsCount(); srcN++ ) {
					float xSrc = neurons.posX[srcN];
					float ySrc = neurons.posY[srcN];
					float zSrc = neurons.posZ[srcN];
					
					float xDst = neurons.posX[srcN];
					float yDst = neurons.posY[srcN];
					float zDst = neurons.posZ[srcN];
					
					if (srcLayer!=dstLayer) {
						Point3f prj = projectNeuron(xDst, yDst, zDst, srcLayer, dstLayer);
						xDst = prj.x();
						yDst = prj.y();
						zDst = prj.z();
					}	
					int[] neighbors = dstLayer.getSpatialHash().getNeighbors(xDst, yDst, zDst);
					
					for (int neighbor=0; neighbor<neighbors.length; neighbor++) {
						int dstN = neighbors[neighbor];
						boolean isInhibitory = neurons.isInhibitory(dstN);
						
						if ((c.getTargetPredicate()==TargetPredicate.ONLY_EXCITATORY && isInhibitory)
							|| (c.getTargetPredicate()==TargetPredicate.ONLY_INHIBITOR && !isInhibitory)){
							continue;
						}
											
						if ( rnd.nextFloat(0f, 1f)>c.getConnectivityFactor() ) {
							continue;
						}

						float maxDistance = 0.0f;
						xDst = neurons.posX[dstN];
						yDst = neurons.posY[dstN];
						zDst = neurons.posZ[dstN];

						switch(c.getDistanceRule()) {
						case ABSOLUTE_VALUE:
							maxDistance = c.getConnectivityDistance();
							break;
						case PERC_OF_DST_LAYER_RADIUS:
							maxDistance = c.getConnectivityDistance() * dstLayer.getLayerConfig().getRadius();
							break;
						case PERC_OF_SRC_LAYER_RADIUS:
							maxDistance = c.getConnectivityDistance() * srcLayer.getLayerConfig().getRadius();
							break;
						default:
							break;							
						}

						float distanceApprox = Maths.distanceFast(xSrc, ySrc, zSrc, xDst, yDst, zDst);
						
						// use a tolerance to compensate approximation
						if ( distanceApprox*0.95f > maxDistance ) {
							continue;
						}

						synapses.putIfAbsent(srcN, new HashSet<>());
						synapses.get(srcN).add(new Synapse(dstN, distanceApprox));
					}
				}
			}			
		}
	}
	
	private Point3f projectNeuron(float xDst, float yDst, float zDst, Layer srcLayer, Layer dstLayer) {
		// Sphere projection
		float u = (xDst + 0.5f); // 0..1
		float v = (yDst + 0.5f); // 0..1

		float theta = (float)(2 * Maths.PI * u);     // longitude
		float phi   = (float)(Maths.PI * (v - 0.5)); // latitude
		float cosPhi = (float)Maths.cos(phi);

		float radius = dstLayer.getLayerConfig().getRadius();
		float x = (float)(cosPhi * Maths.cos(theta) * radius);
		float y = (float)(cosPhi * Maths.sin(theta) * radius);
		float z = (float)(Maths.sin(phi) * radius);
		return new Point3f(x,y,z);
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
