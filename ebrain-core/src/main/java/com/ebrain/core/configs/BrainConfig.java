package com.ebrain.core.configs;

import java.util.ArrayList;
import java.util.List;

public class BrainConfig {

	private List<HemisphereConfig> hemispheresConfigs = new ArrayList<>();
	
	public static synchronized BrainConfigBuilder newBuilder() {
		return new BrainConfigBuilder();
	}
	
	public static class BrainConfigBuilder {
		private final BrainConfig cfg;

		public BrainConfigBuilder() {
			super();
			this.cfg = new BrainConfig();
		}
		
		public BrainConfigBuilder addHemisphere( HemisphereConfig ec ) {
			cfg.hemispheresConfigs.add(ec);
			return this;
		}
		
		public BrainConfig build() {
			return cfg;
		}
	}

	public List<HemisphereConfig> getHemispheresConfigs() {
		return hemispheresConfigs;
	}
}
