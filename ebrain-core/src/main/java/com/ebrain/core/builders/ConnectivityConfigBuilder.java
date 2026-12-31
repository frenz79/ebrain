package com.ebrain.core.builders;

import com.ebrain.core.configs.ConnectivityConfig;
import com.ebrain.core.configs.ConnectivityConfig.DistanceRule;
import com.ebrain.core.configs.ConnectivityConfig.TargetPredicate;

public class ConnectivityConfigBuilder {

	private final ConnectivityConfig cfg;
	private boolean usedRadius = false;
	
	public ConnectivityConfigBuilder() {
		this.cfg = new ConnectivityConfig();
	}
	
	public ConnectivityConfigBuilder same( byte hemisphereId, byte layerId ) {
		this.cfg.setSrcLayer(layerId);
		this.cfg.setDstLayer(layerId);
		this.cfg.setSrcHemisphere(hemisphereId);
		this.cfg.setDstHemisphere(hemisphereId);
		return this;
	}
	
	public ConnectivityConfigBuilder sameHemisphere( byte hemisphereId ) {
		this.cfg.setSrcHemisphere(hemisphereId);
		this.cfg.setDstHemisphere(hemisphereId);
		return this;
	}
	
	public ConnectivityConfigBuilder srcLayer( byte layerId ) {
		this.cfg.setSrcLayer(layerId);
		return this;
	}
	
	public ConnectivityConfigBuilder dstLayer( byte layerId ) {
		this.cfg.setDstLayer(layerId);
		return this;
	}
	
	public ConnectivityConfigBuilder src( byte hemisphereId, byte layerId ) {
		this.cfg.setSrcHemisphere(hemisphereId);
		this.cfg.setSrcLayer(layerId);
		return this;
	}
	
	public ConnectivityConfigBuilder dst( byte hemisphereId, byte layerId ) {
		this.cfg.setDstHemisphere(hemisphereId);
		this.cfg.setDstLayer(layerId);
		return this;
	}
	
	public ConnectivityConfigBuilder factor( float connectivityFactor ) {
		if (connectivityFactor<0 || connectivityFactor>1)
			throw new IllegalArgumentException("connectivityFactor must be [0..1]");

		this.cfg.setConnectivityFactor(connectivityFactor);
		return this;
	}
	
	public ConnectivityConfigBuilder radius( float connectivityDistance ) {
		if (connectivityDistance<0 || connectivityDistance>1)
			throw new IllegalArgumentException("connectivityDistance must be [0..1] when DistanceRule!=ABSOLUTE_VALUE");
		
		usedRadius = true;
		
		this.cfg.setDistanceRule(DistanceRule.PERC_OF_SRC_LAYER_RADIUS);
		this.cfg.setConnectivityDistance(connectivityDistance);
		return this;
	}
	
	public ConnectivityConfigBuilder distance( DistanceRule distanceRule, float connectivityDistance ) {
		if (distanceRule!=DistanceRule.ABSOLUTE_VALUE && (connectivityDistance<0 || connectivityDistance>1))
			throw new IllegalArgumentException("connectivityDistance must be [0..1] when DistanceRule!=ABSOLUTE_VALUE");

		this.cfg.setDistanceRule(distanceRule);
		this.cfg.setConnectivityDistance(connectivityDistance);
		return this;
	}
	
	public ConnectivityConfigBuilder mixedTargetPredicate(float inhibitoryTargetFactor ) {	
		if (inhibitoryTargetFactor<0 || inhibitoryTargetFactor>1)
			throw new IllegalArgumentException("inhibitoryTargetFactor must be [0..1]");

		this.cfg.setTargetPredicate(TargetPredicate.MIXED);
		this.cfg.setInhibitoryTargetFactor(inhibitoryTargetFactor);
		return this;
	}
	
	public ConnectivityConfigBuilder onlyInhibitorTarget() {
		this.cfg.setTargetPredicate(TargetPredicate.ONLY_INHIBITOR);
		return this;
	}
	
	public ConnectivityConfigBuilder onlyExcitatoryTarget() {
		this.cfg.setTargetPredicate(TargetPredicate.ONLY_EXCITATORY);
		return this;
	}
	
	public ConnectivityConfig build() {
		if (this.cfg.getSrcHemisphere()<0 || this.cfg.getSrcLayer()<0)
			throw new IllegalArgumentException("Source not set");
		
		if (this.cfg.getDstHemisphere()<0 || this.cfg.getDstLayer()<0)
			throw new IllegalArgumentException("Target not set");
		
		if (this.cfg.getConnectivityFactor()<0)
			throw new IllegalArgumentException("ConnectivityFactor not set");

		if (this.cfg.getConnectivityDistance()<0)
			throw new IllegalArgumentException("ConnectivityDistance not set");
		
		if (usedRadius 
			&& (this.cfg.getSrcLayer()!=this.cfg.getDstLayer() 
			|| this.cfg.getSrcHemisphere()!=this.cfg.getDstHemisphere()))
				throw new IllegalArgumentException("Layer must be the same when builder uses radius() method");

		return cfg;
	}
}
