package com.ebrain.core.models;

public enum SynapticBranchType {		
	NEAR(0),
	FAR(1),
    FEEDFORWARD(2),
    FEEDBACK(3),
    EXTERNAL(4);
   
	private final int code;
	
	SynapticBranchType(int i) {
		this.code = i;
	}

	public int getCode() {
		return code;
	}

}