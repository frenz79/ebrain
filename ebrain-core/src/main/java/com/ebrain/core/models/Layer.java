package com.ebrain.core.models;

import com.ebrain.core.builders.LayerBuilder;
import com.ebrain.core.configs.LayerConfig;

public class Layer {

	private final byte layerId;
	private final LayerConfig layerConfig;
	private LayerSpatialHash spatialHash;
	private int neuronStartId = -1;
	
	public Layer(LayerConfig layerConfig) {
		this.layerConfig = layerConfig;
		this.layerId = layerConfig.getLayerId();
	}	

	public void initialize() {
		this.spatialHash = new LayerSpatialHash(); 
		this.spatialHash.init(0, 0, 0, 0, 0);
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
