package com.ebrain.core.builders;

import com.ebrain.core.models.CorticalNeurons;

public class CorticalNeuronsBuilder extends AbstractBuilder {

	private final CorticalNeurons neurons;
	
	public CorticalNeuronsBuilder( CorticalNeurons neurons ) {
		this.neurons = neurons;
	}
	
	public CorticalNeuronsBuilder position(float x, float y, float z) {
		neurons.posX[id] = x;
		neurons.posY[id] = y;
		neurons.posZ[id] = z;
		return this;
	}
	
	public CorticalNeuronsBuilder firingRate(float r) {
		neurons.firingRate[id] = r;
		return this;
	}

	public CorticalNeuronsBuilder next() {
		return new CorticalNeuronsBuilder(neurons);
	}

	public CorticalNeurons getNeurons() {
		return neurons;
	}
}
