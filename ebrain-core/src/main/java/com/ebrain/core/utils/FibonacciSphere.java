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
		//  golden spiral / Fibonacci sphere variation
		float t = (float)i/counter;
		float a1 = (float) Maths.acos(1-2*t);
		float a2 = lambda * i;
		float sina1 = (float)Maths.sin(a1)* radius;

		float x = sina1 * (float)Maths.cos(a2);
		float y = sina1 * (float)Maths.sin(a2);
		float z = (float) Maths.cos(a1) * radius;

		return new Point3f(x,y,z);
	}
}
