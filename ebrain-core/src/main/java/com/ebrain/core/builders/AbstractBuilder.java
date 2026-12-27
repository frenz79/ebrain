package com.ebrain.core.builders;

import java.util.concurrent.atomic.AtomicInteger;

public abstract class AbstractBuilder {
	private final AtomicInteger idGen = new AtomicInteger(0);
	
	final int id;
	
	public AbstractBuilder( ) {
		this.id = idGen.getAndIncrement();
	}
	
}
