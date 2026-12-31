package com.ebrain.core.configs;

import java.util.ArrayList;
import java.util.List;

import com.ebrain.core.builders.ConnectivityConfigBuilder;
import com.ebrain.core.configs.HemisphereConfig.HemisphereConfigBuilder;

public class BrainConfig {

	private List<HemisphereConfig> hemispheresConfigs = new ArrayList<>();
	
	private List<ConnectivityConfig> hemispheresConnectivityConfigs = new ArrayList<>();
	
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
		
		public BrainConfigBuilder addHemisphereConnectivity( ConnectivityConfigBuilder cc ) {
			return addHemisphereConnectivity(cc.build());
		}
		
		public BrainConfigBuilder addHemisphereConnectivity( ConnectivityConfig cc ) {
			cfg.hemispheresConnectivityConfigs.add(cc);
			return this;
		}
		
		public BrainConfig build() {
			return cfg;
		}
	}

	public List<HemisphereConfig> getHemispheresConfigs() {
		return hemispheresConfigs;
	}

	public List<ConnectivityConfig> getHemispheresConnectivityConfigs() {
		return hemispheresConnectivityConfigs;
	}
}
