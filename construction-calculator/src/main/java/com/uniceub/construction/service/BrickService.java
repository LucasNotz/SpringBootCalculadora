package com.uniceub.construction.service;

import com.uniceub.construction.entity.Wall;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service responsible for estimating the total number of bricks
 * required to build all walls in the floor plan.
 *
 * <p>Simplification: doors and windows are intentionally ignored.
 * The entire lateral surface of every wall is treated as solid masonry.
 *
 * <p>Algorithm:
 * <pre>
 *   brickFaceArea    = brickLength × brickHeight
 *   totalWallArea    = Σ (wall.length × wall.height)  for all walls
 *   totalBricks      = ceil(totalWallArea / brickFaceArea)
 * </pre>
 *
 * Using {@code Math.ceil} ensures we always round up, avoiding
 * underestimation of materials.
 */
@Service
public class BrickService {

    /**
     * Calculates total bricks needed for all walls.
     *
     * @param walls        list of Wall entities (graph edges)
     * @param brickLength  length of one brick face (metres)
     * @param brickHeight  height of one brick face (metres)
     * @return total number of bricks (rounded up)
     */
    public long calculateTotalBricks(
            List<Wall> walls,
            double brickLength,
            double brickHeight) {

        double totalWallArea = calculateTotalWallArea(walls);
        double brickFaceArea = calculateBrickFaceArea(brickLength, brickHeight);

        return (long) Math.ceil(totalWallArea / brickFaceArea);
    }

    /**
     * Calculates the number of bricks required for a single wall.
     *
     * @param wall         the Wall (graph edge)
     * @param brickLength  length of one brick face (metres)
     * @param brickHeight  height of one brick face (metres)
     * @return number of bricks for this wall (rounded up)
     */
    public long calculateBricksForWall(
            Wall wall,
            double brickLength,
            double brickHeight) {

        double brickFaceArea = calculateBrickFaceArea(brickLength, brickHeight);
        return (long) Math.ceil(wall.getSurfaceArea() / brickFaceArea);
    }

    /**
     * Sums the surface areas of all walls.
     *
     * @param walls list of Wall entities
     * @return total surface area in m²
     */
    public double calculateTotalWallArea(List<Wall> walls) {
        return walls.stream()
                .mapToDouble(Wall::getSurfaceArea)
                .sum();
    }

    /**
     * Calculates the exposed face area of a single brick.
     *
     * @param brickLength brick length (metres)
     * @param brickHeight brick height (metres)
     * @return brick face area in m²
     */
    public double calculateBrickFaceArea(double brickLength, double brickHeight) {
        return brickLength * brickHeight;
    }
}
