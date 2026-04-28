package com.uniceub.construction.service;

import com.uniceub.construction.entity.Wall;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service responsible for calculating the concrete volume required for the
 * "viga baldrame" (strip foundation beam) of all walls in the floor plan.
 *
 * <p>The viga baldrame runs beneath every wall at ground level.
 * Its cross-section is rectangular: width (= wall thickness) × height.
 * The volume for a single wall's foundation segment is:
 * <pre>
 *   volume = vigaWidth × vigaHeight × wallLength
 * </pre>
 * The total foundation volume is the sum over all wall segments.
 *
 * <p>This service operates on the Wall entities (graph edges) persisted
 * during the current calculation session.
 */
@Service
public class FoundationService {

    /**
     * Calculates the total concrete volume for all foundation segments.
     *
     * @param walls      list of Wall entities forming the graph edge set
     * @param vigaHeight height of the viga baldrame cross-section (metres)
     * @param vigaWidth  width of the viga baldrame cross-section (metres)
     * @return total concrete volume in cubic metres (m³)
     */
    public double calculateTotalConcreteVolume(
            List<Wall> walls,
            double vigaHeight,
            double vigaWidth) {

        return walls.stream()
                .mapToDouble(wall -> calculateWallFoundationVolume(wall, vigaHeight, vigaWidth))
                .sum();
    }

    /**
     * Calculates the concrete volume for a single wall's foundation segment.
     *
     * @param wall       the Wall (graph edge) whose foundation is measured
     * @param vigaHeight height of the viga cross-section (metres)
     * @param vigaWidth  width of the viga cross-section (metres)
     * @return concrete volume for this segment in m³
     */
    public double calculateWallFoundationVolume(
            Wall wall,
            double vigaHeight,
            double vigaWidth) {

        // Volume = Width × Height × Length
        return vigaWidth * vigaHeight * wall.getLength();
    }
}
