package com.ebrain.core.builders;

import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Synapses;
import com.ebrain.core.models.SynapticBranchType;
import com.ebrain.core.models.SynapticBranches;
import com.ebrain.core.utils.Maths;

public class SynapsesBuilder extends AbstractBuilder {

	public static final int EXTERNAL_LAYER_ID = 31;
	
	private final Synapses synapses;
	private final CorticalNeurons neurons;
	private final SynapticBranches synapticBranches;
	
	private boolean built = false;
	
	SynapsesBuilder( Synapses synapses, CorticalNeurons neurons, SynapticBranches synapticBranches, int id ) {
		super(id);
		this.synapses = synapses;
		this.neurons = neurons;
		this.synapticBranches = synapticBranches;
		this.synapses.setSynapticBranches(synapticBranches);
	}
	
	public SynapsesBuilder( Synapses synapses, CorticalNeurons neurons, SynapticBranches synapticBranches ) {
		this(synapses, neurons, synapticBranches, 0);
	}
	
	public SynapsesBuilder link( int srcNeuron, int dstNeuron, float nearDistanceThreshold ) {
		float distance = Maths.distance(
				neurons.posX[srcNeuron], neurons.posY[srcNeuron], neurons.posZ[srcNeuron], 
				neurons.posX[dstNeuron], neurons.posY[dstNeuron], neurons.posZ[dstNeuron]);
		
		return link( srcNeuron, dstNeuron, distance, nearDistanceThreshold );
	}
	
	public SynapsesBuilder link( int srcNeuron, int dstNeuron, float distance, float nearDistanceThreshold ) {
		this.synapses.srcNeuronId[id] = srcNeuron;
		this.synapses.dstNeuronId[id] = dstNeuron;	
		
		this.synapses.length[id] = distance;
		int srcLayer = this.neurons.getLayerId(srcNeuron);
		int dstLayer = this.neurons.getLayerId(dstNeuron);
		
		int srcHemisphere = this.neurons.getHemisphereId(srcNeuron);
		int dstHemisphere = this.neurons.getHemisphereId(dstNeuron);
		
		int srcBranchId = -1;
		int dstBranchId = -1;
		this.synapses.srcBranchId[id] = srcBranchId;
		this.synapses.dstBranchId[id] = dstBranchId;
		
		if (srcLayer==EXTERNAL_LAYER_ID) {
			// IN_EXTERNAL
			dstBranchId = this.neurons.getBranchId(dstNeuron, SynapticBranchType.IN_EXTERNAL);
		} else if (dstLayer==EXTERNAL_LAYER_ID) {
			// OUT_EXTERNAL
			srcBranchId = this.neurons.getBranchId(srcNeuron, SynapticBranchType.OUT_EXTERNAL);
		} else if (srcHemisphere!=dstHemisphere) {
			srcBranchId =  this.neurons.getBranchId(srcNeuron, SynapticBranchType.OUT_INTERHEMISPHERE);
			dstBranchId =  this.neurons.getBranchId(dstNeuron, SynapticBranchType.IN_INTERHEMISPHERE);
		} else if (srcLayer==dstLayer) {			 
			if (distance>nearDistanceThreshold){
				// FAR
				srcBranchId = this.neurons.getBranchId(srcNeuron, SynapticBranchType.OUT_FAR);
				dstBranchId = this.neurons.getBranchId(dstNeuron, SynapticBranchType.IN_FAR);
			} else {
				// NEAR
				srcBranchId = this.neurons.getBranchId(srcNeuron, SynapticBranchType.OUT_NEAR);
				dstBranchId = this.neurons.getBranchId(dstNeuron, SynapticBranchType.IN_NEAR);
			}			
		} else if (srcLayer<dstLayer) {
			// FEEDFORWARD
			srcBranchId = this.neurons.getBranchId(srcNeuron, SynapticBranchType.OUT_FEEDFORWARD);
			dstBranchId = this.neurons.getBranchId(dstNeuron, SynapticBranchType.IN_FEEDFORWARD);
		} else if (srcLayer>dstLayer) {
			// FEEDBACK
			srcBranchId = this.neurons.getBranchId(srcNeuron, SynapticBranchType.OUT_FEEDBACK);
			dstBranchId = this.neurons.getBranchId(dstNeuron, SynapticBranchType.IN_FEEDBACK);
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

		return new SynapsesBuilder( synapses, neurons, synapticBranches, id+1);
	}
	
	public Synapses build() {
		this.built = true;
		return synapses;
	}

	public Synapses getSynapses() {
		return synapses;
	}

	public CorticalNeurons getNeurons() {
		return neurons;
	}
	
	public SynapsesBuilder ensureCapacity(int newCapacity) {
		synapses.ensureCapacity(newCapacity);
		return this;
	}

	public SynapticBranches getSynapticBranches() {
		return synapticBranches;
	}
}
