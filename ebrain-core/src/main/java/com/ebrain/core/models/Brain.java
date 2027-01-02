package com.ebrain.core.models;

import com.ebrain.core.builders.BrainBuilder;
import com.ebrain.core.configs.BrainConfig;

public class Brain {

	private final Hemisphere[] hemispheres;
	
	private CorticalNeurons neurons;
	private Synapses synapses;
	
	public Brain(int hemispheresCount) {
		this.hemispheres = new Hemisphere[hemispheresCount];
	}
	
	public static synchronized BrainBuilder newBuilder( BrainConfig cfg ) {
		return new BrainBuilder( cfg );
	}

	public void add(Hemisphere he) {
		this.hemispheres[he.getHemisphereId()] = he;
	}

	public CorticalNeurons getNeurons() {
		return neurons;
	}

	public void setNeurons(CorticalNeurons neurons) {
		this.neurons = neurons;
	}

	public Synapses getSynapses() {
		return synapses;
	}

	public void setSynapses(Synapses synapses) {
		this.synapses = synapses;
	}

	public Hemisphere[] getHemispheres() {
		return hemispheres;
	}
	
	public Hemisphere getHemisphere(byte l) {
		return hemispheres[l];
	}

	public int getHemispheresCount() {
		return hemispheres.length;
	}
}
