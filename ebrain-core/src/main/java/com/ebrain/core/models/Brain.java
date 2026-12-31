package com.ebrain.core.models;

import java.util.ArrayList;
import java.util.List;

import com.ebrain.core.builders.BrainBuilder;
import com.ebrain.core.configs.BrainConfig;

public class Brain {

	private final List<Hemisphere> hemispheres = new ArrayList<>();
	
	private CorticalNeurons neurons;
	private Synapses synapses;
	
	public static synchronized BrainBuilder newBuilder( BrainConfig cfg ) {
		return new BrainBuilder( cfg );
	}

	public void add(Hemisphere he) {
		this.hemispheres.add(he);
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

	public List<Hemisphere> getHemispheres() {
		return hemispheres;
	}
	
	public Hemisphere getHemisphere(byte l) {
		return hemispheres.stream().filter( p -> p.getHemisphereId()==l).findFirst().get();
	}
}
