package com.ebrain.core.configs;

import com.ebrain.core.builders.LayerConfigBuilder;

public class LayerConfig {

	private final byte layerId;
	private final float radius;
	private final int neurons;
	public float inhibitorFreq;
	public SynapticPlasticityConfig synapticPlasticityConfig;
	
	public LayerConfig( byte layerId, float radius, int neurons) {
		this.layerId = layerId;
		this.radius = radius;
		this.neurons = neurons;
	}

	public byte getLayerId() {
		return layerId;
	}
	
	public static synchronized LayerConfigBuilder newBuilder( byte layerId, float radius,int neurons) {
		return new LayerConfigBuilder(layerId, radius, neurons);
	}
	
	public float getRadius() {
		return radius;
	}

	public int getNeurons() {
		return neurons;
	}

	public float getInhibitorFreq() {
		return inhibitorFreq;
	}

	public SynapticPlasticityConfig getSynapticPlasticityConfig() {
		return synapticPlasticityConfig;
	}
}
