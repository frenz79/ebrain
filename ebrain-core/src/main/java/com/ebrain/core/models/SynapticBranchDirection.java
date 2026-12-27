package com.ebrain.core.models;

public enum SynapticBranchDirection {
    INCOMING(0),
    OUTGOING(1);

	private final int code;
	
	SynapticBranchDirection(int v) {
		this.code = v;
	}

	public int getCode() {
		return code;
	}
}