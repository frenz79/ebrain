package com.ebrain.core.builders;

import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Synapses;
import com.ebrain.core.utils.Maths;

public class SynapsesBuilder extends AbstractBuilder {

	private final Synapses synapses;
	private final CorticalNeurons neurons;
	
	public SynapsesBuilder( Synapses synapses, CorticalNeurons neurons ) {
		this.synapses = synapses;
		this.neurons = neurons;
	}
	
	public SynapsesBuilder link( int srcNeuron, int dstNeuron ) {
		synapses.srcNeuronId[id] = srcNeuron;
		synapses.dstNeuronId[id] = dstNeuron;
		synapses.length[id] = Maths.distance(
				neurons.posX[srcNeuron], neurons.posY[srcNeuron], neurons.posZ[srcNeuron], 
				neurons.posX[dstNeuron], neurons.posY[dstNeuron], neurons.posZ[dstNeuron]);
		return this;
	}
	
	public SynapsesBuilder speed( float s ) {
		synapses.baseSpeed[id] = s;
		return this;
	}
	
	public SynapsesBuilder weight( float s ) {
		synapses.weight[id] = s;
		return this;
	}
	
	public SynapsesBuilder eligibility( float s ) {
		synapses.eligibility[id] = s;
		return this;
	}
	
	public SynapsesBuilder conduction( long delayNanos, float myelinFactor ) {
		synapses.delayNanos[id] = delayNanos;
		synapses.myelinFactor[id] = myelinFactor;
		return this;
	}
	
	public SynapsesBuilder branchId( int branch ) {
		synapses.branchId[id] = branch;
		return this;
	}
	
	public SynapsesBuilder next() {
		return new SynapsesBuilder(synapses, neurons);
	}

	public Synapses getSynapses() {
		return synapses;
	}

	public CorticalNeurons getNeurons() {
		return neurons;
	}
}
