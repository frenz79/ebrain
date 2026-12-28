
package com.erain.core;

import org.junit.jupiter.api.Test;

import com.ebrain.core.builders.CorticalNeuronsBuilder;
import com.ebrain.core.builders.SynapsesBuilder;
import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Synapses;

public class TopologyTest {

	@Test
	void testBuilders() throws Exception {
		int synapsesCount = 15;
		int neuronsCount = 8;
		int branchesCount = 6;
		
		CorticalNeuronsBuilder nBld = CorticalNeurons.newBuilder(neuronsCount);
		
		for (int i=0; i<neuronsCount; i++) {
			int layerId = (i<3)?0:(i<6)?1:2;
			nBld = nBld.position(0.0f+i, 0.0f+i, 0.0f+i)
				.firingRate(1.0f)
				.layerId(layerId)
				.next();
		}
		nBld.build();
		
		SynapsesBuilder sBld = Synapses.newBuilder(1.0f, synapsesCount, nBld.getNeurons());
		
		sBld = sBld.link(0, 3).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(0, 4).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(0, 5).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(1, 3).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(1, 4).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(1, 5).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(2, 3).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(2, 4).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(2, 5).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(3, 6).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(3, 7).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(4, 6).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(4, 7).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		
		sBld = sBld.link(5, 6).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).next();
		sBld = sBld.link(5, 7).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f) .next();
		
		sBld.build();
	}
		
}
