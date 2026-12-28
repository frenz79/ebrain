package com.ebrain.core.builders;

import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Synapses;
import com.ebrain.core.models.SynapticBranchType;
import com.ebrain.core.models.SynapticBranches;
import com.ebrain.core.utils.Maths;

public class SynapsesBuilder extends AbstractBuilder {

    private final float nearDistanceThreshold;
	private final Synapses synapses;
	private final CorticalNeurons neurons;
	private final SynapticBranches synapticBranches;
	
	private boolean built = false;
	
	public SynapsesBuilder( float nearDistanceThreshold, Synapses synapses, CorticalNeurons neurons, SynapticBranches synapticBranches ) {
		this.synapses = synapses;
		this.neurons = neurons;
		this.synapticBranches = synapticBranches;
		this.nearDistanceThreshold = nearDistanceThreshold;
	}
	
	public SynapsesBuilder link( int srcNeuron, int dstNeuron ) {
		this.synapses.srcNeuronId[id] = srcNeuron;
		this.synapses.dstNeuronId[id] = dstNeuron;	

		float distance = Maths.distance(
				neurons.posX[srcNeuron], neurons.posY[srcNeuron], neurons.posZ[srcNeuron], 
				neurons.posX[dstNeuron], neurons.posY[dstNeuron], neurons.posZ[dstNeuron]);
		
		this.synapses.length[id] = distance;
		int srcLayer = this.neurons.getLayerId(srcNeuron);
		int dstLayer = this.neurons.getLayerId(dstNeuron);
		
		int srcBranchId = -1;
		int dstBranchId = -1;
		
		if (srcLayer==dstLayer) {			 
			if (distance>this.nearDistanceThreshold){
				// FAR
				srcBranchId = this.neurons.synapticBranchesId[srcNeuron][SynapticBranchType.OUT_FAR.getCode()];
				dstBranchId = this.neurons.synapticBranchesId[dstNeuron][SynapticBranchType.IN_FAR.getCode()];
			} else {
				// NEAR
				srcBranchId = this.neurons.synapticBranchesId[srcNeuron][SynapticBranchType.OUT_NEAR.getCode()];
				dstBranchId = this.neurons.synapticBranchesId[dstNeuron][SynapticBranchType.IN_NEAR.getCode()];
			}			
		} else if (srcLayer<dstLayer) {
			// FEEDFORWARD
			srcBranchId = this.neurons.synapticBranchesId[srcNeuron][SynapticBranchType.OUT_FEEDFORWARD.getCode()];
			dstBranchId = this.neurons.synapticBranchesId[dstNeuron][SynapticBranchType.IN_FEEDFORWARD.getCode()];
		} else if (srcLayer>dstLayer) {
			// FEEDBACK
			srcBranchId = this.neurons.synapticBranchesId[srcNeuron][SynapticBranchType.OUT_FEEDBACK.getCode()];
			dstBranchId = this.neurons.synapticBranchesId[dstNeuron][SynapticBranchType.IN_FEEDBACK.getCode()];
		} else if (srcLayer<0) {
			// IN_EXTERNAL
			dstBranchId = this.neurons.synapticBranchesId[dstNeuron][SynapticBranchType.IN_EXTERNAL.getCode()];
		} else if (dstLayer<0) {
			// OUT_EXTERNAL
			srcBranchId = this.neurons.synapticBranchesId[srcNeuron][SynapticBranchType.OUT_EXTERNAL.getCode()];
		}
		
		if (srcBranchId>=0) {
			this.synapses.srcBranchId[id] = srcBranchId;
			this.synapticBranches.synapses[srcBranchId].add(id);
		}
		if (dstBranchId>=0) {
			this.synapses.dstBranchId[id] = dstBranchId;
			this.synapticBranches.synapses[dstBranchId].add(id);
		}
		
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
	
	public SynapsesBuilder next() {
		if (built==true)
			throw new IllegalStateException("Builder already built");

		return new SynapsesBuilder(nearDistanceThreshold, synapses, neurons, synapticBranches);
	}
	
	public SynapsesBuilder build() {
		this.built = true;
		return this;
	}

	public Synapses getSynapses() {
		return synapses;
	}

	public CorticalNeurons getNeurons() {
		return neurons;
	}

	public float getNearDistanceThreshold() {
		return nearDistanceThreshold;
	}
}
