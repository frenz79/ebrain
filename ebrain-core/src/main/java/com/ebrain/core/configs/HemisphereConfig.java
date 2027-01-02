package com.ebrain.core.configs;

import java.util.ArrayList;
import java.util.List;

import com.ebrain.core.builders.ConductivityConfigBuilder;
import com.ebrain.core.builders.ConnectivityConfigBuilder;
import com.ebrain.core.builders.ExcitatorySynapticPlasticityConfigBuilder;
import com.ebrain.core.builders.InhibitorySynapticPlasticityConfigBuilder;
import com.ebrain.core.builders.LayerConfigBuilder;
import com.ebrain.core.utils.Point3f;

public class HemisphereConfig {

	private List<LayerConfig> layersConfigs = new ArrayList<>();
	
	private List<ConnectivityConfig> connectivityConfigs = new ArrayList<>();
		
	private SynapticPlasticityConfig defaultSynapticPlasticityConfig;
	
	private Point3f center;
	private final byte hemisphereId;
	private final int layersCount;
	
	private HemisphereConfig(byte id, int layersCount) {
		super();
		this.hemisphereId = id;
		this.layersCount = layersCount;
	}
	
	public static synchronized HemisphereConfigBuilder newBuilder(byte id, int layersCount) {
		return new HemisphereConfigBuilder(id, layersCount);
	}
	
	public static class HemisphereConfigBuilder {
		private final HemisphereConfig cfg;

		public HemisphereConfigBuilder(byte id, int hemispheresCount) {
			super();
			this.cfg = new HemisphereConfig(id, hemispheresCount);
		}
		
		public HemisphereConfigBuilder center( Point3f center ) {
			cfg.center = center;
			return this;
		}
		
		public HemisphereConfigBuilder addLayer( LayerConfigBuilder lc ) {
			return addLayer(lc.build());
		}
		
		public HemisphereConfigBuilder addLayer( LayerConfig lc ) {
			cfg.layersConfigs.add(lc);
			return this;
		}
		
		public HemisphereConfigBuilder addConnectivity( ConnectivityConfigBuilder cc ) {
			return addConnectivity(cc.build());
		}
		
		public HemisphereConfigBuilder addConnectivity( ConnectivityConfig cc ) {
			cfg.connectivityConfigs.add(cc);
			return this;
		}
		
		public HemisphereConfigBuilder defaultPlasticityConfig(
				ExcitatorySynapticPlasticityConfigBuilder b1,
				InhibitorySynapticPlasticityConfigBuilder b2,
				ConductivityConfigBuilder b3) {
			return defaultPlasticityConfig(new SynapticPlasticityConfig(b1.build(), b2.build(), b3.build()));
		}
		
		public HemisphereConfigBuilder defaultPlasticityConfig( SynapticPlasticityConfig s ) {
			this.cfg.defaultSynapticPlasticityConfig = s;
			return this;
		}
		
		public HemisphereConfig build() {
			return cfg;
		}
	}

	public Point3f getCenter() {
		return center;
	}

	public byte getId() {
		return hemisphereId;
	}

	public List<LayerConfig> getLayersConfigs() {
		return layersConfigs;
	}

	public List<ConnectivityConfig> getConnectivityConfigs() {
		return connectivityConfigs;
	}

	public int getLayersCount() {
		return layersCount;
	}

	public SynapticPlasticityConfig getDefaultSynapticPlasticityConfig() {
		return defaultSynapticPlasticityConfig;
	}

	public LayerConfig getLayerConfig(byte layerId) {
		var l = layersConfigs.get(layerId);
		if (l.getLayerId()!=layerId)
			throw new IllegalArgumentException("Invalid layer config for layerId:%s".formatted(String.valueOf(layerId)));
		return l;
	}
}
