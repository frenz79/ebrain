package com.ebrain.core.builders;

import com.ebrain.core.configs.SynapticPlasticityConfig.ConductivityConfig;

public class ConductivityConfigBuilder {

	private final ConductivityConfig ret;
	
	public ConductivityConfigBuilder() {
		this.ret = new ConductivityConfig();
	}
	
	public ConductivityConfigBuilder baseSpeed(float BASE_SPEED) {
		if (BASE_SPEED <= 0f) throw new IllegalArgumentException("BASE_SPEED must be > 0");
		ret.BASE_SPEED = BASE_SPEED;
		return this;
	}
	
	public ConductivityConfigBuilder initialMyelinFactor(float INITIAL_MYELIN_FACTOR) {
		if (INITIAL_MYELIN_FACTOR < 0f) throw new IllegalArgumentException("INITIAL_MYELIN_FACTOR must be >= 0");
		ret.INITIAL_MYELIN_FACTOR = INITIAL_MYELIN_FACTOR;
		return this;
	}
	
	private void validate() {
		
	}
	
	public ConductivityConfig build() {
		validate();
		return ret;
	}
}
