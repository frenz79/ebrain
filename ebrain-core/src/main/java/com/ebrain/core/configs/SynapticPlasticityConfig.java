package com.ebrain.core.configs;

import com.ebrain.core.builders.ExcitatorySynapticPlasticityConfigBuilder;
import com.ebrain.core.builders.InhibitorySynapticPlasticityConfigBuilder;

public record SynapticPlasticityConfig(
	ExcitatorySynapticPlasticityConfig excitatory,
	InhibitorySynapticPlasticityConfig inhibitory
) {
	private static final float NOT_SET_FLOAT_VALUE = Float.NaN;
	private static final long NOT_SET_LONG_VALUE = Long.MAX_VALUE;
	
	public static boolean isSet(float f) {
		return f!=NOT_SET_FLOAT_VALUE;
	}
	
	public static boolean isSet(long f) {
		return f!=NOT_SET_LONG_VALUE;
	}
	
	public static boolean isSet(Boolean f) {
		return f!=null;
	}
	
	public static synchronized ExcitatorySynapticPlasticityConfigBuilder newExcitatoryBuilder( ) {
		return new ExcitatorySynapticPlasticityConfigBuilder();
	}
	
	public static synchronized InhibitorySynapticPlasticityConfigBuilder newInhibitoryBuilder( ) {
		return new InhibitorySynapticPlasticityConfigBuilder();
	}	
	
	public static class ExcitatorySynapticPlasticityConfig {
		public float A_PLUS = NOT_SET_FLOAT_VALUE;	
		public float A_MINUS = NOT_SET_FLOAT_VALUE;	
		public long TAU_PLUS = NOT_SET_LONG_VALUE;
		public long TAU_MINUS = NOT_SET_LONG_VALUE;

		public float W_MIN = NOT_SET_FLOAT_VALUE;	
		public float W_MAX = NOT_SET_FLOAT_VALUE;	
		public float W_BASELINE = NOT_SET_FLOAT_VALUE;	

		public long ELIGIBILITY_DECAY_NANOS = NOT_SET_LONG_VALUE;	
		public float HOMEOSTATIC_RATE = NOT_SET_FLOAT_VALUE;	
		public Boolean PLASTIC_DELAY = null;	
		public float PLASTIC_DELAY_MIN = NOT_SET_FLOAT_VALUE;	
		public float PLASTIC_DELAY_MAX = NOT_SET_FLOAT_VALUE;	
		
		public float INITIAL_WEIGHT = NOT_SET_FLOAT_VALUE;

		public ExcitatorySynapticPlasticityConfig overrideWith(ExcitatorySynapticPlasticityConfig other) {
			if (other==null) return this;
			if (isSet(other.A_PLUS)) this.A_PLUS = other.A_PLUS;
			if (isSet(other.A_MINUS)) this.A_MINUS = other.A_MINUS;
			if (isSet(other.TAU_PLUS)) this.TAU_PLUS = other.TAU_PLUS;
			if (isSet(other.TAU_MINUS)) this.A_PLUS = other.TAU_MINUS;
			if (isSet(other.W_MIN)) this.W_MIN = other.W_MIN;
			if (isSet(other.W_MAX)) this.W_MAX = other.W_MAX;
			if (isSet(other.W_BASELINE)) this.W_BASELINE = other.W_BASELINE;
			if (isSet(other.ELIGIBILITY_DECAY_NANOS)) this.ELIGIBILITY_DECAY_NANOS = other.ELIGIBILITY_DECAY_NANOS;
			if (isSet(other.HOMEOSTATIC_RATE)) this.HOMEOSTATIC_RATE = other.HOMEOSTATIC_RATE;
			if (isSet(other.PLASTIC_DELAY)) this.PLASTIC_DELAY = other.PLASTIC_DELAY;
			if (isSet(other.PLASTIC_DELAY_MIN)) this.PLASTIC_DELAY_MIN = other.PLASTIC_DELAY_MIN;
			if (isSet(other.PLASTIC_DELAY_MAX)) this.PLASTIC_DELAY_MAX = other.PLASTIC_DELAY_MAX;
			if (isSet(other.INITIAL_WEIGHT)) this.INITIAL_WEIGHT = other.INITIAL_WEIGHT;
			return this;
		}	
	}
	
	public static class InhibitorySynapticPlasticityConfig {
		public float LEARNING_RATE = NOT_SET_FLOAT_VALUE;
		public float TARGET_FIRING_RATE = NOT_SET_FLOAT_VALUE;
		public float W_MIN = NOT_SET_FLOAT_VALUE;
		public float W_MAX = NOT_SET_FLOAT_VALUE;
		public float INITIAL_WEIGHT = NOT_SET_FLOAT_VALUE;
		
		public InhibitorySynapticPlasticityConfig overrideWith(InhibitorySynapticPlasticityConfig other) {
			if (other==null) return this;
			if (isSet(other.LEARNING_RATE)) this.LEARNING_RATE = other.LEARNING_RATE;
			if (isSet(other.TARGET_FIRING_RATE)) this.TARGET_FIRING_RATE = other.TARGET_FIRING_RATE;
			if (isSet(other.INITIAL_WEIGHT)) this.INITIAL_WEIGHT = other.INITIAL_WEIGHT;
			if (isSet(other.W_MIN)) this.W_MIN = other.W_MIN;
			if (isSet(other.W_MAX)) this.W_MAX = other.W_MAX;
			return this;
		}
	}
}
