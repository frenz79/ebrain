package com.ebrain.core.utils;

public class Maths {

	public static final float distance(float x0, float y0, float z0, float x1, float y1, float z1) {
		// p1.distance(p2);
		return (float) net.jafama.FastMath.sqrtQuick( 
				net.jafama.FastMath.pow2(x0 - x1) 
				+ net.jafama.FastMath.pow2(y0 - y1) 
				+ net.jafama.FastMath.pow2(z0 - z1));
	}

	public static final float clamp(float v, float min, float max) {
		if (v < min) return min;
		if (v > max) return max;
		return v;
	}

	public static final int clamp(int v, int min, int max) {
		return Math.max(min, Math.min(max, v));
	}
}
