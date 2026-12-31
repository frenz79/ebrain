package com.ebrain.core.configs;

import com.ebrain.core.builders.ConnectivityConfigBuilder;

public class ConnectivityConfig {

	public static synchronized ConnectivityConfigBuilder newBuilder( ) {
		return new ConnectivityConfigBuilder();
	}
	
	public static enum TargetPredicate {
		MIXED,
		ONLY_INHIBITOR,
		ONLY_EXCITATORY
	}
	
	public static enum DistanceRule {
		ABSOLUTE_VALUE,
		PERC_OF_SRC_LAYER_RADIUS,
		PERC_OF_DST_LAYER_RADIUS,
	}
	
	private byte srcHemisphere = -1;
	private byte srcLayer = -1;
	
	private byte dstHemisphere = -1;
	private byte dstLayer = -1;
		
	// Connection probability 0..1
	private float connectivityFactor = -1;
	
	// Max distance
	private float connectivityDistance = -1;
	private DistanceRule distanceRule = DistanceRule.PERC_OF_SRC_LAYER_RADIUS;
	
	// 0..1 when MIXED -> perc limiting inhibitory neurons targetting. 
	// 1.0 means non limitations
	// 0.5 would limit by 50% the probability of targetting an inhibitory neuron
	private float inhibitoryTargetFactor = 1.0f;
	// 
	private TargetPredicate targetPredicate = TargetPredicate.MIXED;
	
	public float getConnectivityFactor() {
		return connectivityFactor;
	}
	
	public void setConnectivityFactor(float connectivityFactor) {
		this.connectivityFactor = connectivityFactor;
	}
	
	public float getConnectivityDistance() {
		return connectivityDistance;
	}
	
	public void setConnectivityDistance(float connectivityDistance) {
		this.connectivityDistance = connectivityDistance;
	}
	
	public float getInhibitoryTargetFactor() {
		return inhibitoryTargetFactor;
	}
	
	public void setInhibitoryTargetFactor(float inhibitoryTargetFactor) {
		this.inhibitoryTargetFactor = inhibitoryTargetFactor;
	}
	
	public TargetPredicate getTargetPredicate() {
		return targetPredicate;
	}
	
	public void setTargetPredicate(TargetPredicate targetPredicate) {
		this.targetPredicate = targetPredicate;
	}

	public byte getSrcHemisphere() {
		return srcHemisphere;
	}

	public void setSrcHemisphere(byte srcHemisphere) {
		this.srcHemisphere = srcHemisphere;
	}

	public byte getSrcLayer() {
		return srcLayer;
	}

	public void setSrcLayer(byte srcLayer) {
		this.srcLayer = srcLayer;
	}

	public byte getDstHemisphere() {
		return dstHemisphere;
	}

	public void setDstHemisphere(byte dstHemisphere) {
		this.dstHemisphere = dstHemisphere;
	}

	public byte getDstLayer() {
		return dstLayer;
	}

	public void setDstLayer(byte dstLayer) {
		this.dstLayer = dstLayer;
	}

	public DistanceRule getDistanceRule() {
		return distanceRule;
	}

	public void setDistanceRule(DistanceRule d) {
		this.distanceRule = d;
	}	
}
