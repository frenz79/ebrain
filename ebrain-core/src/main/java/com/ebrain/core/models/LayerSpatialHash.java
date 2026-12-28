package com.ebrain.core.models;

import com.ebrain.core.utils.IntList;
import com.ebrain.core.utils.Maths;

public class LayerSpatialHash {

	// Grid parameters
    public float cellSize;
    public int cellsX;
    public int cellsY;
    public int cellsZ;
    
    // Bounding box
    public float minX, minY, minZ;
    public float maxX, maxY, maxZ;
    
    public IntList[] neurons;
    
	public LayerSpatialHash() {
		
	}
	
	/**
     * Initializes the spatial grid for a specific layer.
     * The bounding box is centered: [-R, +R].
     */
    public void init( float cellSize, int cx, int cy, int cz, float radius) {
        this.cellSize = cellSize;
        this.cellsX = cx;
        this.cellsY = cy;
        this.cellsZ = cz;

        // Bounding box centrato
        this.minX = -radius;
        this.minY = -radius;
        this.minZ = -radius;

        this.maxX = +radius;
        this.maxY = +radius;
        this.maxZ = +radius;

        int totalCells = cx * cy * cz;
        neurons = new IntList[totalCells];
        for (int i = 0; i < totalCells; i++) {
        	neurons[i] = new IntList();
        }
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
        return neurons[idx].toArray();
    }

    private int cellIndex( int x, int y, int z) {
        return (z * cellsY + y) * cellsX + x;
    }
}
