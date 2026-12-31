package com.ebrain.core.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.ebrain.core.configs.HemisphereConfig;

public class Hemisphere {

	private final List<Layer> layers = new ArrayList<>();
	private int neuronsCount = 0;
	private int neuronStartId = -1;
	private final HemisphereConfig hemisphereConfig;
	
	public Hemisphere(HemisphereConfig eConfig) {
		this.hemisphereConfig = eConfig;
	}
	
	public void add(Layer layer) {
		this.layers.add(layer);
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

	public List<Layer> getLayers() {
		return layers;
	}

	public HemisphereConfig getHemisphereConfig() {
		return hemisphereConfig;
	}

	public Layer getLayer(byte l) {
		return layers.stream().filter( p -> p.getLayerId()==l).findFirst().get();
	}

	public byte getHemisphereId() {
		return hemisphereConfig.getId();
	}
}
