package com.ebrain.core.models;

public enum SynapticBranchType {		
	OUT_NEAR(0),
	OUT_FAR(1),
	OUT_EXTERNAL(2),
    OUT_FEEDFORWARD(3),
    OUT_FEEDBACK(4),
    OUT_INTERHEMISPHERE(5),
    
    IN_FEEDFORWARD(6),
    IN_NEAR(7),
	IN_FAR(8),
	IN_EXTERNAL(9),
    IN_FEEDBACK(10),
    IN_INTERHEMISPHERE(11)
    ;
   
	private final int code;
	
	SynapticBranchType(int i) {
		this.code = i;
	}

	public int getCode() {
		return code;
	}

	public static int count() {
		return 12;
	}
}