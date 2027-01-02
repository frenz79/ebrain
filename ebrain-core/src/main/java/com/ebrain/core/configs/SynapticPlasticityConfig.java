package com.ebrain.core.configs;

import com.ebrain.core.builders.ExcitatorySynapticPlasticityConfigBuilder;
import com.ebrain.core.builders.InhibitorySynapticPlasticityConfigBuilder;

public record SynapticPlasticityConfig(
	ExcitatorySynapticPlasticityConfig excitatory,
	InhibitorySynapticPlasticityConfig inhibitory
) {
	
	public static synchronized ExcitatorySynapticPlasticityConfigBuilder newExcitatoryBuilder( ) {
		return new ExcitatorySynapticPlasticityConfigBuilder();
	}
	
	public static synchronized InhibitorySynapticPlasticityConfigBuilder newInhibitoryBuilder( ) {
		return new InhibitorySynapticPlasticityConfigBuilder();
	}	
	
	public static class ExcitatorySynapticPlasticityConfig {
		public float A_PLUS;	
		public float A_MINUS;	
		public long TAU_PLUS;
		public long TAU_MINUS;	

		public float W_MIN;
		public float W_MAX;	
		public float W_BASELINE;

		public long ELIGIBILITY_DECAY_NANOS;	
		public float HOMEOSTATIC_RATE = 0.001f;	
		public boolean PLASTIC_DELAY = false;	
		public float PLASTIC_DELAY_MIN;	
		public float PLASTIC_DELAY_MAX;
		
		public float INITIAL_WEIGHT;
	}
	
	public static class InhibitorySynapticPlasticityConfig {
		public float LEARNING_RATE = 0.005f;
		public float TARGET_FIRING_RATE =  2.5f;
		public float W_MIN;
		public float W_MAX;
		public float INITIAL_WEIGHT;
	}
}
