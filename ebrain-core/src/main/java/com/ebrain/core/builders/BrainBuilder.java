package com.ebrain.core.builders;

import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.ebrain.core.configs.BrainConfig;
import com.ebrain.core.configs.HemisphereConfig;
import com.ebrain.core.configs.LayerConfig;
import com.ebrain.core.models.Brain;
import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Hemisphere;
import com.ebrain.core.models.Layer;
import com.ebrain.core.utils.FibonacciSphere;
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
		
		logger.info("eBrain built!");
		return brain;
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
