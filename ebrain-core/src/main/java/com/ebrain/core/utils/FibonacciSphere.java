package com.ebrain.core.utils;

public final class FibonacciSphere {

	private final float gr;
	private final float lambda;
	private final int counter;
	private final float radius;

	public FibonacciSphere(int counter, float radius) {
		this.gr = (float) (3-Maths.sqrt(5));
		this.lambda = (float) (Maths.PI * gr);
		this.counter = counter;
		this.radius = radius;
	}

	public Point3f getPosition( int i ) {
		float z = 1.0f - 2.0f * (i + 0.5f) / counter;
		float r = (float)Maths.sqrt(1.0f - z * z);
		float theta = lambda * i;
		return new Point3f(
			radius * r * (float)Math.cos(theta),
			radius * r * (float)Math.sin(theta),
			radius * z
		);
	}
}
