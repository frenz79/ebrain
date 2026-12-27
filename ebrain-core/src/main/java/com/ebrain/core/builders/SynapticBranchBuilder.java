package com.ebrain.core.builders;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.ebrain.core.models.CorticalNeurons;
import com.ebrain.core.models.Synapses;
import com.ebrain.core.models.SynapticBranchDirection;
import com.ebrain.core.models.SynapticBranchType;
import com.ebrain.core.models.SynapticBranches;

public class SynapticBranchBuilder extends AbstractBuilder {

	private final Synapses synapses;
	private final SynapticBranches branches;
	private final CorticalNeurons neurons;
	
	private final Map<Integer,List<Integer>> neuronOutBrenches = new HashMap<Integer, List<Integer>>();
	private final Map<Integer,List<Integer>> neuronInBrenches = new HashMap<Integer, List<Integer>>();
	
	private boolean built = false;
	
	public SynapticBranchBuilder( SynapticBranches branches, Synapses synapses, CorticalNeurons neurons ) {
		this.synapses = synapses;
		this.branches = branches;
		this.neurons = neurons;
	}

	public SynapticBranchBuilder potential( float s ) {
		branches.potential[id] = s;
		return this;
	}
	
	public SynapticBranchBuilder inhibition( float s ) {
		branches.inhibition[id] = s;
		return this;
	}
	
	public SynapticBranchBuilder gain( float s ) {
		branches.gain[id] = s;
		return this;
	}
	
	public SynapticBranchBuilder branchType( SynapticBranchType type ) {
		branches.setBranchType(id, type.getCode());
		return this;
	}
	
	public SynapticBranchBuilder direction( SynapticBranchDirection dir ) {
		branches.setDirection(id, dir.getCode());
		return this;
	}

	public SynapticBranchBuilder synapses(int ...syns) {
		branches.synapses[id] = new int[syns.length];
		
		for (int i=0; i<syns.length; i++) {
			int synId = syns[i];
			branches.synapses[id][i] = synId;
			synapses.branchId[synId] = id;
			
			neuronOutBrenches.putIfAbsent(synapses.srcNeuronId[synId], new ArrayList<>());
			neuronOutBrenches.get(synapses.srcNeuronId[synId]).add(id);
			
			neuronInBrenches.putIfAbsent(synapses.dstNeuronId[synId], new ArrayList<>());
			neuronInBrenches.get(synapses.dstNeuronId[synId]).add(id);
		}
		return this;
	}
	
	public SynapticBranchBuilder next() {
		if (built==true)
			throw new IllegalStateException("Builder already built");
		
		return new SynapticBranchBuilder(branches, synapses, neurons);
	}
	
	public void build() {
		for (Entry<Integer, List<Integer>> e : neuronInBrenches.entrySet() ) {
			neurons.inBranches[e.getKey()] = new int[e.getValue().size()];
		}
		for (Entry<Integer, List<Integer>> e : neuronOutBrenches.entrySet() ) {
			neurons.outBranches[e.getKey()] = new int[e.getValue().size()];
		}
		this.built = true;
	}

	public Synapses getSynapses() {
		return synapses;
	}

	public SynapticBranches getBranches() {
		return branches;
	}

	public CorticalNeurons getNeurons() {
		return neurons;
	}
}
