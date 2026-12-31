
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
import com.ebrain.core.models.Brain;
import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Hemisphere;
import com.ebrain.core.models.Layer;
import com.ebrain.core.models.Synapses;
import com.ebrain.core.utils.Maths;
import com.ebrain.core.utils.Point3f;

public class TopologyTest {

	@Test
	void testLayersConnectivity() throws Exception {
		BrainConfig brainCfg = BrainConfig.newBuilder()
			.addHemisphere( HemisphereConfig.newBuilder((byte)0) 
				.center(new Point3f(-1, 1, 0))
				.addLayer( LayerConfig.newBuilder((byte)0, 7.0f, 100)
						.inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)1, 6.0f,  90)
						.inhibitorFreq(0.2f) )
				.addLayer( LayerConfig.newBuilder((byte)2, 5.0f,  80)
						.inhibitorFreq(0.2f) )
				.addConnectivity( ConnectivityConfig.newBuilder()
					.same((byte)0,(byte)0)
					.radius(0.3f)
					.factor(0.3f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)0).dst((byte)0,(byte)1)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.3f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)0).dst((byte)0,(byte)2)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.3f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.same((byte)0,(byte)1)
					.radius(0.3f)
					.factor(0.3f)	
				)
				.addConnectivity( ConnectivityConfig.newBuilder()
					.src((byte)0,(byte)1).dst((byte)0,(byte)2)
					.distance(DistanceRule.PERC_OF_DST_LAYER_RADIUS, 0.5f)
					.factor(0.3f)	
				)
				.build()
			).build();
		
		Brain brain = Brain.newBuilder( brainCfg ).build();
		
		List<ConnectivityConfig> cc = brainCfg.getHemispheresConfigs().get(0).getConnectivityConfigs();
		
		assertEquals(5, cc.size());
		assertEquals(0, cc.get(0).getSrcLayer());
		assertEquals(0, cc.get(0).getDstLayer());
		assertEquals(0.3f, cc.get(0).getConnectivityFactor());
		assertEquals(0.3f, cc.get(0).getConnectivityDistance());
		
	}
	
	@Test
	void testLayerBuilders() throws Exception {
		BrainConfig brainCfg = BrainConfig.newBuilder()
			.addHemisphere( HemisphereConfig.newBuilder((byte)0) 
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
			.addHemisphere( HemisphereConfig.newBuilder((byte)1) 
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
			.addHemisphere( HemisphereConfig.newBuilder((byte)2) 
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
		
		assertEquals( 3, brain.getHemispheres().size() );
		assertEquals( 6, brain.getHemispheres().get(0).getLayers().size() );
		assertEquals( 4, brain.getHemispheres().get(1).getLayers().size() );
		assertEquals( 4, brain.getHemispheres().get(2).getLayers().size() );
		
		assertEquals(   0, brain.getHemispheres().get(0).getLayers().get(0).getNeuronStartId());
		assertEquals( 100, brain.getHemispheres().get(0).getLayers().get(1).getNeuronStartId());
		assertEquals( 190, brain.getHemispheres().get(0).getLayers().get(2).getNeuronStartId());
		assertEquals( 270, brain.getHemispheres().get(0).getLayers().get(3).getNeuronStartId());
		assertEquals( 340, brain.getHemispheres().get(0).getLayers().get(4).getNeuronStartId());
		assertEquals( 400, brain.getHemispheres().get(0).getLayers().get(5).getNeuronStartId());
		assertEquals( 450, brain.getHemispheres().get(1).getLayers().get(0).getNeuronStartId());
		assertEquals( 550, brain.getHemispheres().get(1).getLayers().get(1).getNeuronStartId());
		assertEquals( 640, brain.getHemispheres().get(1).getLayers().get(2).getNeuronStartId());
		assertEquals( 720, brain.getHemispheres().get(1).getLayers().get(3).getNeuronStartId());
		assertEquals( 790, brain.getHemispheres().get(2).getLayers().get(0).getNeuronStartId());
		assertEquals( 890, brain.getHemispheres().get(2).getLayers().get(1).getNeuronStartId());
		assertEquals( 980, brain.getHemispheres().get(2).getLayers().get(2).getNeuronStartId());
		assertEquals(1060, brain.getHemispheres().get(2).getLayers().get(3).getNeuronStartId());
		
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
		
		SynapsesBuilder sBld = Synapses.newBuilder(synapsesCount, nBld.getNeurons());
		
		sBld = sBld.link(0, 3, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(0, 4, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(0, 5, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(1, 3, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(1, 4, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(1, 5, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(2, 3, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(2, 4, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(2, 5, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(3, 6, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(3, 7, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(4, 6, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(4, 7, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(5, 6, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(5, 7, 1.0f).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f) .next();
		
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
