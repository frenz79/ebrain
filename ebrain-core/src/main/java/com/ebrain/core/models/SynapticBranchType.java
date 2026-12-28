package com.ebrain.core.models;

public enum SynapticBranchType {		
	OUT_NEAR(0),
	OUT_FAR(1),
	OUT_EXTERNAL(2),
    OUT_FEEDFORWARD(3),
    OUT_FEEDBACK(4),
    IN_FEEDFORWARD(5),
    IN_NEAR(6),
	IN_FAR(7),
	IN_EXTERNAL(8),
    IN_FEEDBACK(9)
    ;
   
	private final int code;
	
	SynapticBranchType(int i) {
		this.code = i;
	}

	public int getCode() {
		return code;
	}

	public static int count() {
		return 10;
	}
}