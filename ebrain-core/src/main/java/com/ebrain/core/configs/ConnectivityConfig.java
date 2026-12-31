package com.ebrain.core.configs;

public class ConnectivityConfig {

	public static enum ConnectivityTragetPredicate {
		MIXED,
		ONLY_INHIBITOR,
		ONLY_EXCITATORY
	}
	
	private byte srcHemisphere;
	private byte srcLayer;
	
	private byte dstHemisphere;
	private byte dstLayer;
		
	// Connection probability 0..1
	private float connectivityFactor;
	// Max distance 0..1 as perc of 2*radius
	private float connectivityDistance;
	// 0..1 when MIXED -> perc limiting inhibitory neurons targetting. 
	// 1.0 means non limitations
	private float inhibitoryTargetFactor;
	// 
	private ConnectivityTragetPredicate targetPredicate;
	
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
	
	public ConnectivityTragetPredicate getTargetPredicate() {
		return targetPredicate;
	}
	
	public void setTargetPredicate(ConnectivityTragetPredicate targetPredicate) {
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
	
}
