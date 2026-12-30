package com.ebrain.core.utils;

public record Point3f(float x, float y, float z) {

	public Point3f translate(Point3f v) {
		return new Point3f(
			x + v.x,
			y + v.y,
			z + v.z
		);
	}
/**/
}
