package com.ebrain.core.models;

import com.ebrain.core.builders.SynapsesBuilder;

public final class Synapses {

    // --- Topology ---
    public final int[] srcNeuronId;     	// source neuron
    public final int[] dstNeuronId;    		// target neuron
    public final int[] branchId; 			// target branch
    public final float length[];
    public final float baseSpeed[];
    
    // --- Dynamics ---
    public final float[] weight;         	// synaptic weight
    public final float[] eligibility;    	// eligibility trace
    public final long[] lastPreSpikeTime;
    public final long[] lastPostSpikeTime;

    // --- Delay / conduction ---
    public final long[] delayNanos;       	// conduction delay
    public final float[] myelinFactor;   	// conduction speed modifier

    // --- Activity ---
    public final int[] activityCounter;
    public final long[] lastDecayTime;
    
    public Synapses(int totalSynapses) {
        srcNeuronId   = new int[totalSynapses];
        dstNeuronId   = new int[totalSynapses];
        branchId   		 = new int[totalSynapses];
        length           = new float[totalSynapses];
        baseSpeed        = new float[totalSynapses];
        
        weight           = new float[totalSynapses];
        eligibility      = new float[totalSynapses];
        lastPreSpikeTime = new long[totalSynapses];
        lastPostSpikeTime= new long[totalSynapses];

        delayNanos       = new long[totalSynapses];
        myelinFactor     = new float[totalSynapses];

        activityCounter  = new int[totalSynapses];
        lastDecayTime    = new long[totalSynapses];
    }
    
	public static synchronized SynapsesBuilder newBuilder(int totalSynapses, CorticalNeurons neurons) {
		return new SynapsesBuilder(new Synapses(totalSynapses), neurons);
	}
}
