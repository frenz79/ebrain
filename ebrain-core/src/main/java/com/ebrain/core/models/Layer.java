package com.ebrain.core.models;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.ebrain.core.builders.LayerBuilder;
import com.ebrain.core.configs.LayerConfig;
import com.ebrain.core.utils.Point3f;

public class Layer {

	final Logger logger = LogManager.getLogger(this.getClass());
	
	private final byte layerId;
	private final LayerConfig layerConfig;
	private LayerSpatialHash spatialHash;
	private int neuronStartId = -1;
	
	public Layer(LayerConfig layerConfig) {
		this.layerConfig = layerConfig;
		this.layerId = layerConfig.getLayerId();
	}	

	public void initialize(CorticalNeurons neurons, Point3f center) {
		logger.info("initializing layer:{} center:{}", layerId, center);
		this.spatialHash = new LayerSpatialHash();
		float cellScale = 1.5f;
		logger.info("using cellScale:{} building spatial hash",cellScale);
		this.spatialHash.init(layerConfig.getNeurons(), layerConfig.getRadius(), center, cellScale);
		
		for (int n=getNeuronStartId(); n<getNeuronStartId()+getNeuronsCount(); n++) {
			this.spatialHash.insertNeuron(n, neurons.posX[n], neurons.posY[n], neurons.posZ[n]);
		}
	}
	
	public static synchronized LayerBuilder newBuilder( LayerConfig layerConfig ) {
		return new LayerBuilder(layerConfig);
	}

	public byte getLayerId() {
		return layerId;
	}

	public LayerSpatialHash getSpatialHash() {
		return spatialHash;
	}

	public void setSpatialHash(LayerSpatialHash spatialHash) {
		this.spatialHash = spatialHash;
	}

	public LayerConfig getLayerConfig() {
		return layerConfig;
	}

	public int getNeuronsCount() {
		return layerConfig.getNeurons();
	}

	public int getNeuronStartId() {
		return neuronStartId;
	}

	public void setNeuronStartId(int neuronStartId) {
		this.neuronStartId = neuronStartId;
	}	
}
