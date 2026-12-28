package com.ebrain.core.models;

import com.ebrain.core.builders.SynapsesBuilder;

public final class Synapses {

    // --- Topology ---
    public final int[] srcNeuronId;     	// source neuron
    public final int[] dstNeuronId;    		// target neuron
    public final int[] srcBranchId; 		// source branch
    public final int[] dstBranchId; 		// target branch
    public final float length[];
    public final float baseSpeed[];
    
    // --- Plasticity ---
    public final float[] weight;         	// synaptic weight
    public final float[] eligibility;    	// eligibility trace
    public final long[] lastPreSpikeTime;
    public final long[] lastPostSpikeTime;
    public final long[] lastEligibilityTime;
    public final long[] lastHomeostasisTime;
    
    // --- Delay / conduction ---
    public final long[] delayNanos;       	// conduction delay
    public final float[] myelinFactor;   	// conduction speed modifier

    // --- Activity ---
    public final int[] activityCounter;
    public final long[] lastDecayTime;
  
    // bit 0 : enabled (0/1)
    // bit 1 : plasticityType (0 = exc, 1 = inh)
    // bit 2..7 : reserved for future use
    public final byte[] flags;
	    
    public Synapses(int totalSynapses) {
        srcNeuronId   	 = new int[totalSynapses];
        dstNeuronId   	 = new int[totalSynapses];
        srcBranchId 	 = new int[totalSynapses];
        dstBranchId 	 = new int[totalSynapses];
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
        lastEligibilityTime    = new long[totalSynapses];
        lastHomeostasisTime    = new long[totalSynapses];
        
        flags = new byte[totalSynapses];
    }
    
	public static synchronized SynapsesBuilder newBuilder(float nearDistanceThreshold, int totalSynapses, CorticalNeurons neurons) {
		return new SynapsesBuilder(
			nearDistanceThreshold, 
			new Synapses(totalSynapses), 
			neurons, 
			new SynapticBranches(neurons.getTotalNeurons()));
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
}
