package com.ebrain.core.builders;

import com.ebrain.core.configs.SynapsePlasticityConfig.InhibitorySynapticPlasticityConfig;

public class InhibitorySynapticPlasticityConfigBuilder {

	private final InhibitorySynapticPlasticityConfig ret;

	public InhibitorySynapticPlasticityConfigBuilder() {
		this.ret = new InhibitorySynapticPlasticityConfig();
	}

	public InhibitorySynapticPlasticityConfigBuilder withLearningRate(float LEARNING_RATE) {
		if (LEARNING_RATE <= 0f) throw new IllegalArgumentException("LEARNING_RATE must be > 0");
		if (LEARNING_RATE > 1f) throw new IllegalArgumentException("LEARNING_RATE too high");
		ret.LEARNING_RATE = LEARNING_RATE;
		return this;
	}
	
	public InhibitorySynapticPlasticityConfigBuilder withTargetFiringRate(float TARGET_FIRING_RATE) {
		if (TARGET_FIRING_RATE < 0f) throw new IllegalArgumentException("TARGET_FIRING_RATE must be >= 0");
		if (TARGET_FIRING_RATE < 0f || TARGET_FIRING_RATE > 1000f) throw new IllegalArgumentException("TARGET_FIRING_RATE out of range");
		ret.TARGET_FIRING_RATE = TARGET_FIRING_RATE;
		return this;
	}
	
	public InhibitorySynapticPlasticityConfigBuilder withWeights(float INITIAL_WEIGHT, float W_MAX, float W_MIN) {
		if (W_MIN < 0f || W_MAX <= W_MIN) throw new IllegalArgumentException("Invalid weight bounds");
		if (INITIAL_WEIGHT < W_MIN || INITIAL_WEIGHT > W_MAX) throw new IllegalArgumentException("Invalid INITIAL_WEIGHT");
		ret.W_MIN = W_MIN;
		ret.W_MAX = W_MAX;
		ret.INITIAL_WEIGHT = INITIAL_WEIGHT;
		return this;
	}
	
	private void validate() {
		
	}
	
	public InhibitorySynapticPlasticityConfig build() {
		validate();
		return ret;
	}
}
