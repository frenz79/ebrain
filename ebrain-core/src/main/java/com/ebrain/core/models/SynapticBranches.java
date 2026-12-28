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
    // bits 1..3  → branchType (0–7)   // 5 types → fits in 3 bits
    // bit 4      → direction (0–1)    // INCOMING / OUTGOING
    // bits 5..7  → reserved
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

    // --- BranchType (bits 1..3) ---
    // bits 1..3 = branchType
    public void setBranchType(int bId, int typeCode) {
        flags[bId] = (byte)((flags[bId] & 0b11110001) | ((typeCode & 0b111) << 1));
    }

    public int getBranchTypeCode(int bId) {
        return (flags[bId] >> 1) & 0b111;
    }
    
    private final int branchTypeFlag(int bId) {
    	return ((flags[bId] >> 1) & 0b111);
    }
    
    public boolean isExternalBranchType(int bId) {
    	int f = branchTypeFlag(bId);
    	return f == SynapticBranchType.IN_EXTERNAL.getCode() || f == SynapticBranchType.OUT_EXTERNAL.getCode();
    }
    
    public boolean isNearBranchType(int bId) {
    	int f = branchTypeFlag(bId);
    	return f == SynapticBranchType.IN_NEAR.getCode() || f == SynapticBranchType.OUT_NEAR.getCode();
    }
    
    public boolean isFarBranchType(int bId) {
    	int f = branchTypeFlag(bId);
    	return f == SynapticBranchType.IN_FAR.getCode() || f == SynapticBranchType.OUT_FAR.getCode();
    }
     
    public boolean isFeedFwdBranchType(int bId) {
    	int f = branchTypeFlag(bId);
    	return f == SynapticBranchType.IN_FEEDFORWARD.getCode() || f == SynapticBranchType.OUT_FEEDFORWARD.getCode();
    }
    
    public boolean isFeedBackBranchType(int bId) {
    	int f = branchTypeFlag(bId);
    	return f == SynapticBranchType.IN_FEEDBACK.getCode() || f == SynapticBranchType.OUT_FEEDBACK.getCode();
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
