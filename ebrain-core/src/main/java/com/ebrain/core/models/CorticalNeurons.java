package com.ebrain.core.models;

import com.ebrain.core.builders.CorticalNeuronsBuilder;

public class CorticalNeurons {

	// Position
	public final float[] posX;
	public final float[] posY;
	public final float[] posZ;
	
	// Dynamic properties
	public final float[] firingRate;
	public final long[]  lastRateUpdate;
	public final long[]  lastSpikeTime;
	public final long[]  lastProcessTime;

	// Topology
    public int[][] synapticBranchesId;
	
	// bits 0..4  → layerId (0–31)
	// bit  5     → isActive
	// bit  6     → pendingFire
	// bit  7     → inhibitory
	public final byte[] flags;

	public final int totalNeurons;
	
	public CorticalNeurons( int totalNeurons ) {
		this.posX = new float[totalNeurons];
		this.posY = new float[totalNeurons];
		this.posZ = new float[totalNeurons];
		this.firingRate = new float[totalNeurons];
		this.lastRateUpdate = new long[totalNeurons];
		this.lastSpikeTime = new long[totalNeurons];
		this.lastProcessTime = new long[totalNeurons];
		this.flags = new byte[totalNeurons];
		this.synapticBranchesId = new int[totalNeurons][SynapticBranchType.count()];
		this.totalNeurons = totalNeurons;
		
		// Initialize all branchesId
		int branchIdGen = 0;
		for (int i=0; i<totalNeurons; i++) {
			for (int j=0; j<SynapticBranchType.count(); j++) {
				this.synapticBranchesId[i][j] = branchIdGen++;
			}
		}
	}

	public static synchronized CorticalNeuronsBuilder newBuilder(int totalNeurons) {
		return new CorticalNeuronsBuilder(new CorticalNeurons(totalNeurons));
	}
	
	public void setLayerId(int neuronId, int layer) {
		flags[neuronId] = (byte)((flags[neuronId] & 0b11100000) | (layer & 0b00011111));
	}

	public int getLayerId(int neuronId) {
		return flags[neuronId] & 0b00011111;
	}

	public void setActive(int neuronId) {
		flags[neuronId] |= 0b00100000;
	}

	public void clearActive(int neuronId) {
		flags[neuronId] &= 0b11011111;
	}

	public boolean isActive(int neuronId) {
		return (flags[neuronId] & 0b00100000) != 0;
	}

	public void setPendingFire(int neuronId) {
		flags[neuronId] |= 0b01000000;
	}

	public void clearPendingFire(int neuronId) {
		flags[neuronId] &= 0b10111111;
	}

	public boolean hasPendingFire(int neuronId) {
		return (flags[neuronId] & 0b01000000) != 0;
	}

	public void setInhibitory(int neuronId) {
		flags[neuronId] |= 0b10000000;
	}

	public void clearInhibitory(int neuronId) {
		flags[neuronId] &= 0b01111111;
	}

	public boolean isInhibitory(int neuronId) {
		return (flags[neuronId] & 0b10000000) != 0;
	}

	public int getTotalNeurons() {
		return totalNeurons;
	}
}
