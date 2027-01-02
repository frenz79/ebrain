package com.ebrain.core.configs;

import com.ebrain.core.builders.ConductivityConfigBuilder;
import com.ebrain.core.builders.ExcitatorySynapticPlasticityConfigBuilder;
import com.ebrain.core.builders.InhibitorySynapticPlasticityConfigBuilder;

public record SynapticPlasticityConfig(
	ExcitatorySynapticPlasticityConfig excitatory,
	InhibitorySynapticPlasticityConfig inhibitory,
	ConductivityConfig conductivity
) {
	private static final float NOT_SET_FLOAT_VALUE = Float.NaN;
	private static final long NOT_SET_LONG_VALUE = Long.MAX_VALUE;
	
	public static boolean isSet(float f) {
		return !Float.isNaN(f);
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
	
	public static synchronized ConductivityConfigBuilder newConductivityBuilder( ) {
		return new ConductivityConfigBuilder();
	}
	
	public static class ConductivityConfig {
		public float BASE_SPEED = NOT_SET_FLOAT_VALUE;	
		public float INITIAL_MYELIN_FACTOR = NOT_SET_FLOAT_VALUE;
		
		public ConductivityConfig overrideWith(ConductivityConfig other) {
			if (other==null) return this;
			ConductivityConfig ret = this.copy();
			
			if (isSet(other.BASE_SPEED)) ret.BASE_SPEED = other.BASE_SPEED;
			if (isSet(other.INITIAL_MYELIN_FACTOR)) ret.INITIAL_MYELIN_FACTOR = other.INITIAL_MYELIN_FACTOR;
			return ret.validate();
		}

		private ConductivityConfig validate() {
			if (!isSet(BASE_SPEED) 
			 || !isSet(INITIAL_MYELIN_FACTOR)) {
				throw new IllegalArgumentException("Invalid fields detected after merge");
			}
			// TODO: validate values too
			return this;
		}

		private ConductivityConfig copy() {
			ConductivityConfig ret = new ConductivityConfig();
			ret.BASE_SPEED = this.BASE_SPEED;	
			ret.INITIAL_MYELIN_FACTOR = this.INITIAL_MYELIN_FACTOR;	
			return ret;
		}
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
			ExcitatorySynapticPlasticityConfig ret = this.copy();
			
			if (isSet(other.A_PLUS)) ret.A_PLUS = other.A_PLUS;
			if (isSet(other.A_MINUS)) ret.A_MINUS = other.A_MINUS;
			if (isSet(other.TAU_PLUS)) ret.TAU_PLUS = other.TAU_PLUS;
			if (isSet(other.TAU_MINUS)) ret.TAU_MINUS = other.TAU_MINUS;
			if (isSet(other.W_MIN)) ret.W_MIN = other.W_MIN;
			if (isSet(other.W_MAX)) ret.W_MAX = other.W_MAX;
			if (isSet(other.W_BASELINE)) ret.W_BASELINE = other.W_BASELINE;
			if (isSet(other.ELIGIBILITY_DECAY_NANOS)) ret.ELIGIBILITY_DECAY_NANOS = other.ELIGIBILITY_DECAY_NANOS;
			if (isSet(other.HOMEOSTATIC_RATE)) ret.HOMEOSTATIC_RATE = other.HOMEOSTATIC_RATE;
			if (isSet(other.PLASTIC_DELAY)) ret.PLASTIC_DELAY = other.PLASTIC_DELAY;
			if (isSet(other.PLASTIC_DELAY_MIN)) ret.PLASTIC_DELAY_MIN = other.PLASTIC_DELAY_MIN;
			if (isSet(other.PLASTIC_DELAY_MAX)) ret.PLASTIC_DELAY_MAX = other.PLASTIC_DELAY_MAX;
			if (isSet(other.INITIAL_WEIGHT)) ret.INITIAL_WEIGHT = other.INITIAL_WEIGHT;
			return ret.validate();
		}
		
		private ExcitatorySynapticPlasticityConfig validate() {
			if (!isSet(A_PLUS) 
			 || !isSet(A_MINUS)
			 || !isSet(TAU_PLUS)
			 || !isSet(TAU_MINUS)
			 || !isSet(W_MIN)
			 || !isSet(W_MAX)
			 || !isSet(W_BASELINE)
			 || !isSet(ELIGIBILITY_DECAY_NANOS)
			 || !isSet(HOMEOSTATIC_RATE)
			 || !isSet(PLASTIC_DELAY)
			 || !isSet(PLASTIC_DELAY_MIN)
			 || !isSet(PLASTIC_DELAY_MAX)
			 || !isSet(INITIAL_WEIGHT) ) {
				throw new IllegalArgumentException("Invalid fields detected after merge");
			}
			// TODO: validate values too
			return this;
		}

		private ExcitatorySynapticPlasticityConfig copy() {
			ExcitatorySynapticPlasticityConfig ret = new ExcitatorySynapticPlasticityConfig();
			ret.A_PLUS = this.A_PLUS;	
			ret.A_MINUS = this.A_MINUS;	
			ret.TAU_PLUS = this.TAU_PLUS;
			ret.TAU_MINUS = this.TAU_MINUS;

			ret.W_MIN = this.W_MIN;	
			ret.W_MAX = this.W_MAX;	
			ret.W_BASELINE = this.W_BASELINE;	

			ret.ELIGIBILITY_DECAY_NANOS = this.ELIGIBILITY_DECAY_NANOS;	
			ret.HOMEOSTATIC_RATE = this.HOMEOSTATIC_RATE;	
			ret.PLASTIC_DELAY = this.PLASTIC_DELAY;	
			ret.PLASTIC_DELAY_MIN = this.PLASTIC_DELAY_MIN;	
			ret.PLASTIC_DELAY_MAX = this.PLASTIC_DELAY_MAX;	
			
			ret.INITIAL_WEIGHT = this.INITIAL_WEIGHT;			
			return ret;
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
			InhibitorySynapticPlasticityConfig ret = this.copy();
			
			if (isSet(other.LEARNING_RATE)) ret.LEARNING_RATE = other.LEARNING_RATE;
			if (isSet(other.TARGET_FIRING_RATE)) ret.TARGET_FIRING_RATE = other.TARGET_FIRING_RATE;
			if (isSet(other.INITIAL_WEIGHT)) ret.INITIAL_WEIGHT = other.INITIAL_WEIGHT;
			if (isSet(other.W_MIN)) ret.W_MIN = other.W_MIN;
			if (isSet(other.W_MAX)) ret.W_MAX = other.W_MAX;
			return ret.validate();
		}

		private InhibitorySynapticPlasticityConfig validate() {
			if (!isSet(LEARNING_RATE) 
			 || !isSet(TARGET_FIRING_RATE)
			 || !isSet(INITIAL_WEIGHT)
			 || !isSet(W_MIN)
			 || !isSet(W_MAX)) {
				throw new IllegalArgumentException("Invalid fields detected after merge");
			}
			// TODO: validate values too
			return this;
		}

		private InhibitorySynapticPlasticityConfig copy() {
			InhibitorySynapticPlasticityConfig ret = new InhibitorySynapticPlasticityConfig();
			ret.LEARNING_RATE = this.LEARNING_RATE;	
			ret.TARGET_FIRING_RATE = this.TARGET_FIRING_RATE;	
			ret.INITIAL_WEIGHT = this.INITIAL_WEIGHT;
			ret.W_MIN = this.W_MIN;
			ret.W_MAX = this.W_MAX;
			return ret;
		}
	}
}
