package com.ebrain.core.models;

import java.util.Arrays;

import com.ebrain.core.builders.SynapsesBuilder;

public final class Synapses {

	// --- Topology ---
	public int[] srcNeuronId;     	// source neuron
	public int[] dstNeuronId;    		// target neuron
	public int[] srcBranchId; 		// source branch
	public int[] dstBranchId; 		// target branch
	public float length[];
	public float baseSpeed[];

	// --- Plasticity ---
	public float[] weight;         	// synaptic weight
	public float[] eligibility;    	// eligibility trace
	public long[] lastPreSpikeTime;
	public long[] lastPostSpikeTime;
	public long[] lastEligibilityTime;
	public long[] lastHomeostasisTime;

	// --- Delay / conduction ---
	public long[] delayNanos;       	// conduction delay
	public float[] myelinFactor;   	// conduction speed modifier

	// --- Activity ---
	public int[] activityCounter;
	public long[] lastDecayTime;

	// bit 0 : enabled (0/1)
	// bit 1 : plasticityType (0 = exc, 1 = inh)
	// bit 2..7 : reserved for future use
	public byte[] flags;

	private int totalSynapses;
	private boolean prepareCalled = false;
	
	private SynapticBranches synapticBranches;
	
	public Synapses(int totalSynapses) {
		this.srcNeuronId = new int[totalSynapses];
		this.dstNeuronId = new int[totalSynapses];
		this.srcBranchId = new int[totalSynapses];
		this.dstBranchId = new int[totalSynapses];
		this.length      = new float[totalSynapses];
		this.baseSpeed   = new float[totalSynapses];

		this.flags = new byte[totalSynapses];
		this.totalSynapses = totalSynapses;
	}

	public synchronized void prepareForDynamicData() {
		if (prepareCalled)
			throw new IllegalArgumentException("prepareForDynamicData() has already been called");
		
		this.weight           = new float[totalSynapses];
		this.eligibility      = new float[totalSynapses];
		this.lastPreSpikeTime = new long[totalSynapses];
		this.lastPostSpikeTime= new long[totalSynapses];

		this.delayNanos       = new long[totalSynapses];
		this.myelinFactor     = new float[totalSynapses];

		this.activityCounter  = new int[totalSynapses];
		this.lastDecayTime    = new long[totalSynapses];
		this.lastEligibilityTime    = new long[totalSynapses];
		this.lastHomeostasisTime    = new long[totalSynapses];
		
		prepareCalled = true;
	}
	
	public void ensureCapacity(int newCapacity) {
		this.srcNeuronId   = Arrays.copyOf(srcNeuronId, newCapacity);
		this.dstNeuronId   = Arrays.copyOf(dstNeuronId, newCapacity);
		this.srcBranchId   = Arrays.copyOf(srcBranchId, newCapacity);
		this.dstBranchId   = Arrays.copyOf(dstBranchId, newCapacity);
		this.length        = Arrays.copyOf(length, newCapacity);
		this.baseSpeed     = Arrays.copyOf(baseSpeed, newCapacity);
		this.flags 		   = Arrays.copyOf(flags, newCapacity);
		this.totalSynapses = newCapacity;
	}

	public static synchronized SynapsesBuilder newBuilder( int totalSynapses, CorticalNeurons neurons) {
		return new SynapsesBuilder(
				new Synapses(totalSynapses), 
				neurons, 
				new SynapticBranches(neurons.getTotalNeurons()));
	}

	public void compact() {
		synapticBranches.compact();
	}
	
	public void setEnabled( int synId ) {
		flags[synId] |= 0b00000001; // set bit 0
	}

	public void setDisabled( int synId ) {
		flags[synId] &= 0b11111110; // clear bit 0
	}

	public boolean isEnabled( int synId ) {
		return (flags[synId] & 0b00000001) != 0;
	}

	public void setPlasticityType(int synId, boolean isExcitatory) {
		if (isExcitatory) {
			flags[synId] &= 0b11111101;
		} else {    	   
			flags[synId] |= 0b00000010;
		}
	}

	public boolean isExcitatory(int synId) {
		return (flags[synId] & 0b00000010) == 0;
	}

	public boolean isInhibitory (int synId) {
		return (flags[synId] & 0b00000010) != 0;
	}

	public SynapticBranches getSynapticBranches() {
		return synapticBranches;
	}

	public void setSynapticBranches(SynapticBranches synapticBranches) {
		this.synapticBranches = synapticBranches;
	}
}
