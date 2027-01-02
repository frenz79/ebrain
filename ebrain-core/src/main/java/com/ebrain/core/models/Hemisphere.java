package com.ebrain.core.models;

import com.ebrain.core.configs.HemisphereConfig;

public class Hemisphere {

	private Layer[] layers;
	private int neuronsCount = 0;
	private int neuronStartId = -1;
	private final HemisphereConfig hemisphereConfig;
	
	public Hemisphere(HemisphereConfig eConfig) {
		this.hemisphereConfig = eConfig;
		this.layers = new Layer[hemisphereConfig.getLayersCount()];
	}
	
	public void add(Layer layer) {
		this.layers[layer.getLayerId()] = layer;
		neuronsCount += layer.getNeuronsCount();
	}

	public int getNeuronsCount() {
		return neuronsCount;
	}

	public int getNeuronStartId() {
		return neuronStartId;
	}

	public void setNeuronStartId(int neuronStartId) {
		this.neuronStartId = neuronStartId;
	}

	public Layer[] getLayers() {
		return layers;
	}
	
	public int getLayersCount() {
		return layers.length;
	}

	public HemisphereConfig getHemisphereConfig() {
		return hemisphereConfig;
	}

	public Layer getLayer(byte l) {
		return layers[l];
	}

	public byte getHemisphereId() {
		return hemisphereConfig.getId();
	}
}
