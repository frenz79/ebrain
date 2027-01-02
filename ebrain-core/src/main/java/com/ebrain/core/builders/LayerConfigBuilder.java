package com.ebrain.core.builders;

import com.ebrain.core.configs.LayerConfig;
import com.ebrain.core.configs.SynapticPlasticityConfig;

public class LayerConfigBuilder {
	private final LayerConfig cfg;

	public LayerConfigBuilder( byte layerId, float radius, int neurons) {
		super();
		this.cfg = new LayerConfig(layerId, radius, neurons);
	}
			
	public LayerConfigBuilder inhibitorFreq( float freq ) {
		this.cfg.inhibitorFreq = freq;
		return this;
	}
	
	public LayerConfigBuilder plasticityConfig(
			ExcitatorySynapticPlasticityConfigBuilder b1,
			InhibitorySynapticPlasticityConfigBuilder b2,
			ConductivityConfigBuilder b3) {
		return plasticityConfig(new SynapticPlasticityConfig(b1.build(), b2.build(), b3.build()));
	}
	
	public LayerConfigBuilder plasticityConfig(
			ExcitatorySynapticPlasticityConfigBuilder b1,
			InhibitorySynapticPlasticityConfigBuilder b2) {
		return plasticityConfig(new SynapticPlasticityConfig(b1.build(), b2.build(), null));
	}
	
	public LayerConfigBuilder plasticityConfig( SynapticPlasticityConfig s ) {
		this.cfg.synapticPlasticityConfig = s;
		return this;
	}
	
	public LayerConfig build() {
		return this.cfg;
	}
}