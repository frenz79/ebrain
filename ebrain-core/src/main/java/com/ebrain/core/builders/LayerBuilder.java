package com.ebrain.core.builders;

import com.ebrain.core.configs.LayerConfig;
import com.ebrain.core.models.Layer;

public class LayerBuilder {

	private final Layer layer;
	
	public LayerBuilder( LayerConfig layerConfig ) {
		this.layer = new Layer( layerConfig );
	}

}
