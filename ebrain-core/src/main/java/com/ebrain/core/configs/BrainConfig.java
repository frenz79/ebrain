package com.ebrain.core.configs;

import java.util.ArrayList;
import java.util.List;

import com.ebrain.core.builders.ConnectivityConfigBuilder;
import com.ebrain.core.configs.HemisphereConfig.HemisphereConfigBuilder;

public class BrainConfig {

	private List<HemisphereConfig> hemispheresConfigs = new ArrayList<>();
	
	private List<ConnectivityConfig> hemispheresConnectivityConfigs = new ArrayList<>();
	
	private final int hemisphereCount;
	private long randomSeed = 1;
	
	public BrainConfig(int hemisphereCount) {
		this.hemisphereCount = hemisphereCount;
	}
	
	public static synchronized BrainConfigBuilder newBuilder(int hemisphereCount) {
		return new BrainConfigBuilder(hemisphereCount);
	}
	
	public static class BrainConfigBuilder {
		private final BrainConfig cfg;

		public BrainConfigBuilder(int hemisphereCount) {
			super();
			this.cfg = new BrainConfig(hemisphereCount);
		}
		
		public BrainConfigBuilder addHemisphere( HemisphereConfigBuilder ec ) {
			return addHemisphere(ec.build());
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
		
		public BrainConfigBuilder randomSeed(long seed) {
			cfg.randomSeed = seed;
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

	public int getHemisphereCount() {
		return hemisphereCount;
	}

	public long getRandomSeed() {
		return randomSeed;
	}
}
