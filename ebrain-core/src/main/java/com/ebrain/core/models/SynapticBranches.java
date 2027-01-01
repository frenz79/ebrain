package com.ebrain.core.models;

import com.ebrain.core.utils.IntList;

public final class SynapticBranches {
	
	// dynamic state
    public final float[] potential;
    public final float[] activity;
    public final float[] inhibition;
    public final float[] gain;
    public final long[] lastProcessTime;
    public final int[] spikeCount;

    // topology
    public IntList[] synapses;
    
    // bit 0      → active
    public byte[] flags;  

    public SynapticBranches(int totalNeurons) {
    	int totalBranches = totalNeurons * SynapticBranchType.count();
        potential 		= new float[totalBranches];
        activity  		= new float[totalBranches];
        inhibition      = new float[totalBranches];
        gain            = new float[totalBranches];
        lastProcessTime = new long[totalBranches];
        spikeCount      = new int[totalBranches];
        flags       	= new byte[totalBranches];
        synapses       	= new IntList[totalBranches];
        // Preallocate
        for(int i=0; i<totalBranches; i++) {
        	synapses[i] = new IntList();
        }
    }    

    // --- active flag (bit 0) ---
    public void setActive(int bId) {
        flags[bId] |= 0b00000001;
    }

    public void clearActive(int bId) {
        flags[bId] &= 0b11111110;
    }

    public boolean isActive(int bId) {
        return (flags[bId] & 0b00000001) != 0;
    }

    public void setActive(int bId, boolean active) {
    	if (active)
    		setActive(bId);
    	else
    		clearActive(bId);
	}
    
    public void compact() {
    	for(int i=0; i<synapses.length; i++) {
    		synapses[i].compact();
    	}
    }
}
