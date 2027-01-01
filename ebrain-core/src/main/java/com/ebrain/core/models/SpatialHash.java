package com.ebrain.core.models;

import com.ebrain.core.utils.IntList;
import com.ebrain.core.utils.Maths;
import com.ebrain.core.utils.Point3f;

public class SpatialHash {

	// Grid parameters
    public double cellSize;
    public int cellsX;
    public int cellsY;
    public int cellsZ;
    
    // Bounding box
    public float minX, minY, minZ;
    public float maxX, maxY, maxZ;
    
    private IntList[] neurons;
    
	public SpatialHash() {
		
	}
	
	/**
     * Initializes the spatial grid for a specific layer.
     * The bounding box is centered: [-R, +R].
     */
    public void init( int neuronCount, float radius, Point3f center, float cellScale) {
    	if (neuronCount<=0) {
    		throw new IllegalArgumentException("Invalid neuronCount");
    	}
    	if (radius<=0) {
    		throw new IllegalArgumentException("Invalid radius");
    	}
    	if (cellScale<=0 ) {
    		throw new IllegalArgumentException("Invalid cellScale");
    	}
    	
    	double spacing = Maths.sqrt(4.0 * Maths.PI * radius * radius / neuronCount);
    	    	
        this.cellSize = spacing * cellScale;
        
        int gridSize =  Maths.max(1, (int)Math.ceil(2.0*radius/cellSize));
        
        this.cellsX = gridSize;
        this.cellsY = gridSize;
        this.cellsZ = gridSize;

        // Bounding box centrato
        this.minX = center.x()-radius;
        this.minY = center.y()-radius;
        this.minZ = center.z()-radius;

        this.maxX = center.x()+radius;
        this.maxY = center.y()+radius;
        this.maxZ = center.z()+radius;

        int totalCells = (int) Math.multiplyExact(Math.multiplyExact(cellsX, cellsY), cellsZ);
        
        neurons = new IntList[totalCells];
    }
    
    /**
     * Inserts a neuron into the correct spatial cell.
     */
    public void insertNeuron(int neuronId, float x, float y, float z) {
        int cx = (int)((x - minX) / cellSize);
        int cy = (int)((y - minY) / cellSize);
        int cz = (int)((z - minZ) / cellSize);

        cx = Maths.clamp(cx, 0, cellsX - 1);
        cy = Maths.clamp(cy, 0, cellsY - 1);
        cz = Maths.clamp(cz, 0, cellsZ - 1);

        int idx = cellIndex(cx, cy, cz);
        
        if (neurons[idx]==null)
        	neurons[idx] = new IntList();
        
        neurons[idx].add(neuronId);
    }
    
    /**
     * Returns all neurons in the same spatial cell as neuronId.
     */
    public int[] getNeighbors(float x, float y, float z) {
        int cx = (int)((x - minX) / cellSize);
        int cy = (int)((y - minY) / cellSize);
        int cz = (int)((z - minZ) / cellSize);

        cx = Maths.clamp(cx, 0, cellsX - 1);
        cy = Maths.clamp(cy, 0, cellsY - 1);
        cz = Maths.clamp(cz, 0, cellsZ - 1);

        int idx = cellIndex( cx, cy, cz);
        IntList list = neurons[idx];
        
        return list==null?new int[0] : list.getInternalArray();
    }

    private int cellIndex( int x, int y, int z) {
        return (z * cellsY + y) * cellsX + x;
    }
    
    public int[] getNeighbors(float x, float y, float z, float searchDistance) {
    	if (searchDistance<=0)
    		throw new IllegalArgumentException("Invalid searchDistance");
    	
    	int minCx = Maths.clamp((int)Math.floor((x - searchDistance - minX)/cellSize), 0, cellsX-1);
    	int maxCx = Maths.clamp((int)Math.floor((x + searchDistance - minX)/cellSize), 0, cellsX-1);
    	
    	int minCy = Maths.clamp((int)Math.floor((y - searchDistance - minY)/cellSize), 0, cellsY-1);
    	int maxCy = Maths.clamp((int)Math.floor((y + searchDistance - minY)/cellSize), 0, cellsY-1);

    	int minCz = Maths.clamp((int)Math.floor((z - searchDistance - minZ)/cellSize), 0, cellsZ-1);
    	int maxCz = Maths.clamp((int)Math.floor((z + searchDistance - minZ)/cellSize), 0, cellsZ-1);

    	IntList result = new IntList();
    	
    	for (int cz=minCz; cz<maxCz; cz++) {
    		for (int cy=minCy; cy<maxCy; cy++) {
    			for (int cx=minCx; cx<maxCx; cx++) {
    				IntList cell = neurons[cellIndex(cx, cy, cz)];
    				if (cell==null) continue;
    				
    				int[] data = cell.getData();
    				
    				for (int i=0; i<cell.size(); i++) {
    					result.add(data[i]);
    				}
    	    	}	
        	}
    	}
    	return result.getInternalArray();
    }

	public double getCellSize() {
		return cellSize;
	}
}
