package com.ebrain.core.models;

import com.ebrain.core.builders.CorticalNeuronsBuilder;
import com.ebrain.core.utils.Point3f;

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

	public final byte[] layerId;
	public final byte[] hemisphereId;
	
	// bit  1     → isActive
	// bit  2     → pendingFire
	// bit  3     → inhibitory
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
		this.layerId = new byte[totalNeurons];
		this.hemisphereId = new byte[totalNeurons];
		this.flags = new byte[totalNeurons];
		this.totalNeurons = totalNeurons;
	}
	
	public int getBranchId(int neuronId, SynapticBranchType type) {
		return neuronId * SynapticBranchType.count() + type.getCode();
	}

	public static synchronized CorticalNeuronsBuilder newBuilder(int totalNeurons) {
		return new CorticalNeuronsBuilder(new CorticalNeurons(totalNeurons));
	}
	
	public void setLayerId(int neuronId, byte l) {
		layerId[neuronId] = l;
	}
	
	public void setHemisphereId(int neuronId, byte h) {
		hemisphereId[neuronId] = h;
	}

	public byte getHemisphereId(int neuronId) {
		return hemisphereId[neuronId];
	}
	
	public byte getLayerId(int neuronId) {
		return layerId[neuronId];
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

	public void setPosition(int neuronId, Point3f position) {
		this.posX[neuronId] = position.x();
		this.posY[neuronId] = position.y();
		this.posZ[neuronId] = position.z();
	}
}
