package com.ebrain.core.models;

import com.ebrain.core.builders.SynapticBranchBuilder;

public final class SynapticBranches {
	
	// dynamic state
    public final float[] potential;
    public final float[] activity;
    public final float[] inhibition;
    public final float[] gain;
    public final long[] lastProcessTime;
    public final int[] spikeCount;

    // topology
    public int[][] synapses;
    
    // bit 0      → active
    // bits 1..3  → branchType (0–7)   // 5 types → fits in 3 bits
    // bit 4      → direction (0–1)    // INCOMING / OUTGOING
    // bits 5..7  → reserved
    public byte[] flags;  

    public SynapticBranches(int totalBranches) {
        potential = new float[totalBranches];
        activity  = new float[totalBranches];
        inhibition      = new float[totalBranches];
        gain            = new float[totalBranches];
        lastProcessTime = new long[totalBranches];
        spikeCount      = new int[totalBranches];
        flags       	= new byte[totalBranches];
        synapses       	= new int[totalBranches][];
    }

    public static synchronized SynapticBranchBuilder newBuilder(int totalBranches, Synapses synapses, CorticalNeurons neurons) {
		return new SynapticBranchBuilder(new SynapticBranches(totalBranches), synapses, neurons);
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

    // --- BranchType (bits 1..3) ---
    // bits 1..3 = branchType
    public void setBranchType(int bId, int typeCode) {
        flags[bId] = (byte)((flags[bId] & 0b11110001) | ((typeCode & 0b111) << 1));
    }

    public int getBranchTypeCode(int bId) {
        return (flags[bId] >> 1) & 0b111;
    }
    
    public boolean isExternalBranchType(int bId) {
    	return ((flags[bId] >> 1) & 0b111) == SynapticBranchType.EXTERNAL.getCode();
    }
    
    public boolean isNearBranchType(int bId) {
    	return ((flags[bId] >> 1) & 0b111) == SynapticBranchType.NEAR.getCode();
    }
    
    public boolean isFarBranchType(int bId) {
    	return ((flags[bId] >> 1) & 0b111) == SynapticBranchType.FAR.getCode();
    }
    
    public boolean isFeedFwdBranchType(int bId) {
    	return ((flags[bId] >> 1) & 0b111) == SynapticBranchType.FEEDFORWARD.getCode();
    }
    
    public boolean isFeedBackBranchType(int bId) {
    	return ((flags[bId] >> 1) & 0b111) == SynapticBranchType.FEEDBACK.getCode();
    }

    // --- Direction (bit 4) ---
    public void setDirection(int bId, int dirCode) {
        flags[bId] = (byte)((flags[bId] & 0b11101111) | ((dirCode & 1) << 4));
    }
    
    public int getDirectionCode(int bId) {
        return (flags[bId] >> 4) & 1;
    }
    
    public boolean isIncoming(int bId) {
        return ((flags[bId] >> 4) & 1) == SynapticBranchDirection.INCOMING.getCode();
    }

    public boolean isOutgoing(int bId) {
        return ((flags[bId] >> 4) & 1) == SynapticBranchDirection.OUTGOING.getCode();
    }
}
