
package com.erain.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.ebrain.core.builders.CorticalNeuronsBuilder;
import com.ebrain.core.builders.SynapsesBuilder;
import com.ebrain.core.configs.BrainConfig;
import com.ebrain.core.configs.ConnectivityConfig;
import com.ebrain.core.configs.ConnectivityConfig.DistanceRule;
import com.ebrain.core.configs.HemisphereConfig;
import com.ebrain.core.configs.LayerConfig;
import com.ebrain.core.configs.SynapticPlasticityConfig;
import com.ebrain.core.models.Brain;
import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Hemisphere;
import com.ebrain.core.models.Layer;
import com.ebrain.core.models.Synapses;
import com.ebrain.core.utils.Maths;
import com.ebrain.core.utils.Point3f;

public class TopologyTest {

	@Test
	void testSynapticPlasticity() throws Exception {
		BrainConfig brainCfg = BrainConfig.newBuilder(1)
			.addHemisphere( HemisphereConfig.newBuilder((byte)0, 3) 
				.center(new Point3f(-1, 1, 0))
				.defaultPlasticityConfig(
					SynapticPlasticityConfig.newExcitatoryBuilder()
				       .STDP(0.010f, 0.009f, 60_000_000L, 120_000_000L)
				       .weights(0.05f, 0.25f, 0.15f, 0.20f)
				       .eligibilityDecaySeconds(0.995f)
				       .plasticity(30f, 5f)
				       .homeostaticRate(0.010f),
					SynapticPlasticityConfig.newInhibitoryBuilder()
				       .weights(0.80f, 3.0f, 0.2f)
				       .learningRate(0.005f)
				       .targetFiringRate(2.5f),   
				    SynapticPlasticityConfig.newConductivityBuilder()
				       .baseSpeed(1.0f)
				       .initialMyelinFactor(0.2f))
				.addLayer( LayerConfig.newBuilder((byte)0, 7.0f, 100).inhibitorFreq(0.2f)
						.plasticityConfig(
							SynapticPlasticityConfig.newExcitatoryBuilder()
				                .STDP(0.020f, 0.018f, 90_000_000L, 150_000_000L)
				                .weights(0.05f, 0.25f, 0.17f, 0.20f)
				                .eligibilityDecaySeconds(0.990f)
				                .plasticity(10f, 2f)
				                .homeostaticRate(0.020f),
							SynapticPlasticityConfig.newInhibitoryBuilder()
				                .weights(1.80f, 4.0f, 0.5f)
				                .learningRate(0.015f)
				                .targetFiringRate(2.7f)
						))
				.addLayer( LayerConfig.newBuilder((byte)1, 6.0f,  90).inhibitorFreq(0.2f) 
						.plasticityConfig(
							SynapticPlasticityConfig.newExcitatoryBuilder(),
							SynapticPlasticityConfig.newInhibitoryBuilder()
						))
				.addLayer( LayerConfig.newBuilder((byte)2, 5.0f,  80).inhibitorFreq(0.2f) 
						.plasticityConfig(
							SynapticPlasticityConfig.newExcitatoryBuilder(),
							SynapticPlasticityConfig.newInhibitoryBuilder()
						))				
				.addConnectivity( ConnectivityConfig.newBuilder()
					.same((byte)0,(byte)0)
					.radius(0.5f)
					.factor(0.8f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)0).dst((byte)0,(byte)1)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)0).dst((byte)0,(byte)2)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.same((byte)0,(byte)1)
					.radius(0.5f)
					.factor(0.8f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)1).dst((byte)0,(byte)2)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f)	
				)
			).build();
		
		Brain brain = Brain.newBuilder( brainCfg ).build();
		
		List<ConnectivityConfig> cc = brainCfg.getHemispheresConfigs().get(0).getConnectivityConfigs();
		
		assertEquals(5, cc.size());
		assertEquals(0, cc.get(0).getSrcLayer());
		assertEquals(0, cc.get(0).getDstLayer());
		assertEquals(0.8f, cc.get(0).getConnectivityFactor());
		assertEquals(0.5f, cc.get(0).getConnectivityDistance());
	}
	
	/**
	 * Run with:
	-ea
	-Xmx8000m
	-XX:+UseCompactObjectHeaders
	
	2027-01-01 19:21:51 [main] INFO  com.ebrain.core.builders.BrainBuilder - Creating Intra-Hemisphere Synapses
	2027-01-01 19:22:01 [main] INFO  com.ebrain.core.builders.BrainBuilder - Created:117343384 Synapses in:9829ms
	2027-01-01 19:22:01 [main] INFO  com.ebrain.core.builders.BrainBuilder - Merging and storing into Synapses SOA
	2027-01-01 19:22:11 [main] INFO  com.ebrain.core.builders.BrainBuilder - Creating Extra-Hemisphere Synapses
	2027-01-01 19:22:11 [main] INFO  com.ebrain.core.builders.BrainBuilder - Created:4662517 Synapses in:453ms
	2027-01-01 19:22:11 [main] INFO  com.ebrain.core.builders.BrainBuilder - Merging and storing into Synapses SOA
	2027-01-01 19:22:26 [main] INFO  com.ebrain.core.builders.BrainBuilder - eBrain built in 34357ms
	 */
	@Test
	void testLargeBrainBuild() throws Exception {
		BrainConfig brainCfg = BrainConfig.newBuilder(3)
			.addHemisphere( HemisphereConfig.newBuilder((byte)0, 6) 
				.center(new Point3f(-1, 1, 0))
				.addLayer( LayerConfig.newBuilder((byte)0, 7.0f, 10000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)1, 6.0f,  9000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)2, 5.0f,  8000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)3, 4.0f,  7000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)4, 3.0f,  6000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)5, 2.0f,  5000).inhibitorFreq(0.2f) )
				
				// Same layer synapses
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)0,(byte)0).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)0,(byte)1).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)0,(byte)2).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)0,(byte)3).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)0,(byte)4).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)0,(byte)5).radius(0.5f).factor(0.8f))
				
				// FF synapses
				// 0 -> 1
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)0).dst((byte)0,(byte)1)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 0 -> 2
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)0).dst((byte)0,(byte)2)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 1 -> 2
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)1).dst((byte)0,(byte)2)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 1 -> 3
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)1).dst((byte)0,(byte)3)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 2 -> 3
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)2).dst((byte)0,(byte)3)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 3 -> 4
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)3).dst((byte)0,(byte)4)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 4 -> 5
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)4).dst((byte)0,(byte)5)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				
				// FB synapses
				// 5 -> 4
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)5).dst((byte)0,(byte)4)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 5 -> 2
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)5).dst((byte)0,(byte)2)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 5 -> 1
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)5).dst((byte)0,(byte)1)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 4 -> 3
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)4).dst((byte)0,(byte)3)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
			)
			.addHemisphere( HemisphereConfig.newBuilder((byte)1, 4) 
				.center(new Point3f(1, 1, 0))
				.addLayer( LayerConfig.newBuilder((byte)0, 5.0f, 10000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)1, 4.0f,  9000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)2, 3.0f,  8000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)3, 2.0f,  7000).inhibitorFreq(0.2f) )
				
				// Same layer sinapses
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)1,(byte)0).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)1,(byte)1).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)1,(byte)2).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)1,(byte)3).radius(0.5f).factor(0.8f))

				// FF synapses
				// 0 -> 1
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)1,(byte)0).dst((byte)1,(byte)1)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 0 -> 2
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)1,(byte)0).dst((byte)1,(byte)2)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 1 -> 2
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)1,(byte)1).dst((byte)1,(byte)2)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 1 -> 3
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)1,(byte)1).dst((byte)1,(byte)3)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 2 -> 3
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)1,(byte)2).dst((byte)1,(byte)3)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
								
				// FB synapses
				// 3 -> 2
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)1,(byte)3).dst((byte)1,(byte)2)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 3 -> 1
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)1,(byte)3).dst((byte)1,(byte)1)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
			)
			.addHemisphere( HemisphereConfig.newBuilder((byte)2, 4) 
				.center(new Point3f(0, -1, 0))
				.addLayer( LayerConfig.newBuilder((byte)0, 5.0f, 10000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)1, 4.0f,  9000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)2, 3.0f,  8000).inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)3, 2.0f,  7000).inhibitorFreq(0.2f) )
				
				// Same layer sinapses
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)2,(byte)0).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)2,(byte)1).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)2,(byte)2).radius(0.5f).factor(0.8f))
				.addConnectivity( ConnectivityConfig.newBuilder().same((byte)2,(byte)3).radius(0.5f).factor(0.8f))

				// FF synapses
				// 0 -> 1
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)2,(byte)0).dst((byte)2,(byte)1)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 0 -> 2
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)2,(byte)0).dst((byte)2,(byte)2)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 1 -> 2
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)2,(byte)1).dst((byte)2,(byte)2)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 1 -> 3
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)2,(byte)1).dst((byte)2,(byte)3)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 2 -> 3
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)2,(byte)2).dst((byte)2,(byte)3)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
								
				// FB synapses
				// 3 -> 2
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)2,(byte)3).dst((byte)2,(byte)2)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				// 3 -> 1
				.addConnectivity( ConnectivityConfig.newBuilder()
						.src((byte)2,(byte)3).dst((byte)2,(byte)1)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
				
			)
			// Hemispheres connectivity
			// 0.5 -> 1.3
			.addHemisphereConnectivity(ConnectivityConfig.newBuilder()
						.src((byte)0,(byte)5).dst((byte)1,(byte)3)
						.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
						.factor(0.8f))
			// 0.5 -> 2.3
			.addHemisphereConnectivity(ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)5).dst((byte)2,(byte)3)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f))
			// 0.4 -> 1.3
			.addHemisphereConnectivity(ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)4).dst((byte)1,(byte)3)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f))
			// 0.4 -> 2.3
			.addHemisphereConnectivity(ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)4).dst((byte)2,(byte)3)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f))
			// 1.3 -> 0.4
			.addHemisphereConnectivity(ConnectivityConfig.newBuilder()
					.src((byte)1,(byte)3).dst((byte)0,(byte)4)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f))
			// 2.3 -> 0.4
			.addHemisphereConnectivity(ConnectivityConfig.newBuilder()
					.src((byte)2,(byte)3).dst((byte)0,(byte)4)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f))
			.build();
		
		Brain brain = Brain.newBuilder( brainCfg ).build();
	}
	
	@Test
	void testLayersConnectivity() throws Exception {
		BrainConfig brainCfg = BrainConfig.newBuilder(1)
			.addHemisphere( HemisphereConfig.newBuilder((byte)0, 3) 
				.center(new Point3f(-1, 1, 0))
				.addLayer( LayerConfig.newBuilder((byte)0, 7.0f, 100)
						.inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)1, 6.0f,  90)
						.inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)2, 5.0f,  80)
						.inhibitorFreq(0.2f) )
				.addConnectivity( ConnectivityConfig.newBuilder()
					.same((byte)0,(byte)0)
					.radius(0.5f)
					.factor(0.8f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)0).dst((byte)0,(byte)1)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)0).dst((byte)0,(byte)2)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.same((byte)0,(byte)1)
					.radius(0.5f)
					.factor(0.8f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)1).dst((byte)0,(byte)2)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.8f)	
				)
				.build()
			).build();
		
		Brain brain = Brain.newBuilder( brainCfg ).build();
		
		List<ConnectivityConfig> cc = brainCfg.getHemispheresConfigs().get(0).getConnectivityConfigs();
		
		assertEquals(5, cc.size());
		assertEquals(0, cc.get(0).getSrcLayer());
		assertEquals(0, cc.get(0).getDstLayer());
		assertEquals(0.8f, cc.get(0).getConnectivityFactor());
		assertEquals(0.5f, cc.get(0).getConnectivityDistance());
	}
	
	@Test
	void testLayerBuilders() throws Exception {
		BrainConfig brainCfg = BrainConfig.newBuilder(3)
			.addHemisphere( HemisphereConfig.newBuilder((byte)0, 6) 
				.center(new Point3f(-1, 1, 0))
				.addLayer( LayerConfig.newBuilder((byte)0, 7.0f, 100)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)1, 6.0f,  90)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)2, 5.0f,  80)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)3, 4.0f,  70)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)4, 3.0f,  60)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)5, 2.0f,  50)
						.inhibitorFreq(0.2f).build() )
				.build()
			)
			.addHemisphere( HemisphereConfig.newBuilder((byte)1, 4) 
				.center(new Point3f(1, 1, 0))
				.addLayer( LayerConfig.newBuilder((byte)0, 5.0f, 100)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)1, 4.0f,  90)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)2, 3.0f,  80)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)3, 2.0f,  70)
						.inhibitorFreq(0.2f).build() )
				.build()
			)
			.addHemisphere( HemisphereConfig.newBuilder((byte)2, 4) 
				.center(new Point3f(0, -1, 0))
				.addLayer( LayerConfig.newBuilder((byte)0, 5.0f, 100)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)1, 4.0f,  90)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)2, 3.0f,  80)
						.inhibitorFreq(0.2f).build() )
				.addLayer( LayerConfig.newBuilder((byte)3, 2.0f,  70)
						.inhibitorFreq(0.2f).build() )
				.build()
			).build();
		
		Brain brain = Brain.newBuilder( brainCfg ).build();
		
		assertEquals( 3, brain.getHemispheres().length );
		assertEquals( 6, brain.getHemispheres()[0].getLayers().length );
		assertEquals( 4, brain.getHemispheres()[1].getLayers().length );
		assertEquals( 4, brain.getHemispheres()[2].getLayers().length );
		
		assertEquals(   0, brain.getHemispheres()[0].getLayers()[0].getNeuronStartId());
		assertEquals( 100, brain.getHemispheres()[0].getLayers()[1].getNeuronStartId());
		assertEquals( 190, brain.getHemispheres()[0].getLayers()[2].getNeuronStartId());
		assertEquals( 270, brain.getHemispheres()[0].getLayers()[3].getNeuronStartId());
		assertEquals( 340, brain.getHemispheres()[0].getLayers()[4].getNeuronStartId());
		assertEquals( 400, brain.getHemispheres()[0].getLayers()[5].getNeuronStartId());
		assertEquals( 450, brain.getHemispheres()[1].getLayers()[0].getNeuronStartId());
		assertEquals( 550, brain.getHemispheres()[1].getLayers()[1].getNeuronStartId());
		assertEquals( 640, brain.getHemispheres()[1].getLayers()[2].getNeuronStartId());
		assertEquals( 720, brain.getHemispheres()[1].getLayers()[3].getNeuronStartId());
		assertEquals( 790, brain.getHemispheres()[2].getLayers()[0].getNeuronStartId());
		assertEquals( 890, brain.getHemispheres()[2].getLayers()[1].getNeuronStartId());
		assertEquals( 980, brain.getHemispheres()[2].getLayers()[2].getNeuronStartId());
		assertEquals(1060, brain.getHemispheres()[2].getLayers()[3].getNeuronStartId());
		
		for ( Hemisphere e : brain.getHemispheres() ) {
			for ( Layer l : e.getLayers() ) {
				for ( int n=l.getNeuronStartId(); n<l.getNeuronStartId() + l.getNeuronsCount(); n++) {
					Point3f center = e.getHemisphereConfig().getCenter();
					CorticalNeurons neurons = brain.getNeurons();
					assertEquals(
						l.getLayerConfig().getRadius(),
						Maths.distance(
							neurons.posX[n],
							neurons.posY[n],
							neurons.posZ[n], 
							center.x(),
							center.y(),
							center.z()
						),
						0.0001f
					);
				}
			}
		}
	}
	
	@Test
	void testNeuronsAndSynapseBuilders() throws Exception {
		int synapsesCount = 15;
		int neuronsCount = 8;
		
		CorticalNeuronsBuilder nBld = CorticalNeurons.newBuilder(neuronsCount);
		
		for (int i=0; i<neuronsCount; i++) {
			byte layerId = (byte)((i<3)?0:(i<6)?1:2);
			nBld = nBld.position(0.0f+(i+1), 0.0f+(i+1), 0.0f+(i+1))
				.firingRate(1.0f)
				.layerId(layerId)
				.next();
		}
		nBld.build();
		
		SynapsesBuilder sBld = Synapses.newBuilder(synapsesCount, nBld.getNeurons())
				.prepareForDynamicData();
		
		sBld = sBld.append(0, 3, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.append(0, 4, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.append(0, 5, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.append(1, 3, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.append(1, 4, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.append(1, 5, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.append(2, 3, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.append(2, 4, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.append(2, 5, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.append(3, 6, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.append(3, 7, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.append(4, 6, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.append(4, 7, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.append(5, 6, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.append(5, 7, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld.build();
		
		assertEquals(neuronsCount, nBld.getNeurons().getTotalNeurons());
		for (int i=0; i<neuronsCount; i++) {
			assertNotEquals(0.0f, nBld.getNeurons().posX[i] );
			assertNotEquals(0.0f, nBld.getNeurons().posY[i] );
			assertNotEquals(0.0f, nBld.getNeurons().posZ[i] );
		}
		
		assertEquals(0 , sBld.getSynapses().srcNeuronId[0] );
		assertEquals(3 , sBld.getSynapses().dstNeuronId[0] );
		
		assertEquals(5 , sBld.getSynapses().srcNeuronId[14] );
		assertEquals(7 , sBld.getSynapses().dstNeuronId[14] );
	}
		
}
