
package com.erain.core;

import org.junit.jupiter.api.Test;

import com.ebrain.core.builders.CorticalNeuronsBuilder;
import com.ebrain.core.builders.SynapsesBuilder;
import com.ebrain.core.builders.SynapticBranchBuilder;
import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Synapses;
import com.ebrain.core.models.SynapticBranchDirection;
import com.ebrain.core.models.SynapticBranchType;
import com.ebrain.core.models.SynapticBranches;

public class TopologyTest {

	@Test
	void testBuilders() throws Exception {
		int synapsesCount = 15;
		int neuronsCount = 8;
		int branchesCount = 6;
		
		CorticalNeuronsBuilder nBld = CorticalNeurons.newBuilder(neuronsCount);
		
		for (int i=0; i<neuronsCount; i++) {
			nBld = nBld.position(0.0f+i, 0.0f+i, 0.0f+i)
				.firingRate(1.0f)
				.next();
		}
		
		SynapsesBuilder sBld = Synapses.newBuilder(synapsesCount, nBld.getNeurons());
		
		sBld = sBld.link(0, 3).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(0).next();
		sBld = sBld.link(0, 4).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(0).next();
		sBld = sBld.link(0, 5).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(0).next();
		
		sBld = sBld.link(1, 3).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(1).next();
		sBld = sBld.link(1, 4).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(1).next();
		sBld = sBld.link(1, 5).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(1).next();
		
		sBld = sBld.link(2, 3).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(2).next();
		sBld = sBld.link(2, 4).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(2).next();
		sBld = sBld.link(2, 5).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(2).next();
		
		sBld = sBld.link(3, 6).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(3).next();
		sBld = sBld.link(3, 7).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(3).next();
		
		sBld = sBld.link(4, 6).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(4).next();
		sBld = sBld.link(4, 7).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(4).next();
		
		sBld = sBld.link(5, 6).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(5).next();
		sBld = sBld.link(5, 7).eligibility(1.0f).conduction(1, 1.0f).speed(2.0f).branchId(5).next();
		
		SynapticBranchBuilder sbBld = SynapticBranches.newBuilder(branchesCount, sBld.getSynapses(), nBld.getNeurons());
		sbBld = sbBld.branchType(SynapticBranchType.NEAR).potential(1.0f).direction(SynapticBranchDirection.INCOMING)
				.synapses(0,1,2)
				.next();
		sbBld = sbBld.branchType(SynapticBranchType.NEAR).potential(1.0f).direction(SynapticBranchDirection.INCOMING)
				.synapses(3,4,5)
				.next();
		sbBld = sbBld.branchType(SynapticBranchType.NEAR).potential(1.0f).direction(SynapticBranchDirection.INCOMING)
				.synapses(6,7,8)
				.next();
		sbBld = sbBld.branchType(SynapticBranchType.NEAR).potential(1.0f).direction(SynapticBranchDirection.INCOMING)
				.synapses(9,10)
				.next();
		sbBld = sbBld.branchType(SynapticBranchType.NEAR).potential(1.0f).direction(SynapticBranchDirection.INCOMING)
				.synapses(11,12)
				.next();
		sbBld = sbBld.branchType(SynapticBranchType.NEAR).potential(1.0f).direction(SynapticBranchDirection.INCOMING)
				.synapses(13,14)
				.next();
	
		sbBld.build();
				
	}
		
}
