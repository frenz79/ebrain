package com.ebrain.core.builders;

import com.ebrain.core.models.CorticalNeurons;

public class CorticalNeuronsBuilder extends AbstractBuilder {

	private final CorticalNeurons neurons;
	private boolean built = false;
	
	public CorticalNeuronsBuilder( CorticalNeurons neurons ) {
		this(neurons, 0);
	}
	
	CorticalNeuronsBuilder( CorticalNeurons neurons, int id ) {
		super(id);
		this.neurons = neurons;
	}
	
	public CorticalNeuronsBuilder position(float x, float y, float z) {
		neurons.posX[id] = x;
		neurons.posY[id] = y;
		neurons.posZ[id] = z;
		return this;
	}
	
	public CorticalNeuronsBuilder layerId(byte layerId) {
		neurons.setLayerId(id, layerId);
		return this;
	}
	
	public CorticalNeuronsBuilder firingRate(float r) {
		neurons.firingRate[id] = r;
		return this;
	}

	public CorticalNeuronsBuilder next() {
		if (built==true)
			throw new IllegalStateException("Builder already built");

		return new CorticalNeuronsBuilder(neurons, id+1);
	}

	public CorticalNeurons build() {
		this.built = true;
		return neurons;
	}
	
	public CorticalNeurons getNeurons() {
		return neurons;
	}
}
