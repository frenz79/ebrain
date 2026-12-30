package com.ebrain.core.configs;

import com.ebrain.core.utils.Point3f;

public class LayerConfig {

	private final byte layerId;
	private final float radius;
	private final int neurons;
	private float inhibitorFreq;
	private Point3f center;
	private byte hemisphereId;
	
	private LayerConfig( byte layerId, float radius, int neurons) {
		this.layerId = layerId;
		this.radius = radius;
		this.neurons = neurons;
	}

	public byte getLayerId() {
		return layerId;
	}
	
	public static synchronized LayerConfigBuilder newBuilder( byte layerId, float radius,int neurons) {
		return new LayerConfigBuilder(layerId, radius, neurons);
	}
	
	public static class LayerConfigBuilder {
		private final LayerConfig cfg;

		public LayerConfigBuilder( byte layerId, float radius, int neurons) {
			super();
			this.cfg = new LayerConfig(layerId, radius, neurons);
		}
		
		public LayerConfigBuilder center( Point3f center ) {
			cfg.center = center;
			return this;
		}
				
		public LayerConfigBuilder inhibitorFreq( float freq ) {
			cfg.inhibitorFreq = freq;
			return this;
		}
		
		public LayerConfig build() {
			return cfg;
		}
	}

	public float getRadius() {
		return radius;
	}

	public int getNeurons() {
		return neurons;
	}

	public Point3f getCenter() {
		return center;
	}

	public byte getHemisphereId() {
		return hemisphereId;
	}

	public float getInhibitorFreq() {
		return inhibitorFreq;
	}

	public void setHemisphereId(byte hemisphereId) {
		this.hemisphereId = hemisphereId;
	}
}
