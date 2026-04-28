package com.uniceub.construction.service;

import com.uniceub.construction.dto.CalculationDTOs.*;
import com.uniceub.construction.entity.Pillar;
import com.uniceub.construction.entity.Wall;
import com.uniceub.construction.repository.PillarRepository;
import com.uniceub.construction.repository.WallRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Orchestration service that:
 * <ol>
 *   <li>Persists the submitted graph (Pillars + Walls) to the database.</li>
 *   <li>Resolves wall lengths from canvas pixel coordinates using the
 *       Euclidean distance formula scaled by {@code scaleMetresPerPixel}.</li>
 *   <li>Delegates concrete volume calculation to {@link FoundationService}.</li>
 *   <li>Delegates brick count calculation to {@link BrickService}.</li>
 *   <li>Assembles and returns the full {@link CalculationResponse}.</li>
 * </ol>
 *
 * <p>Each call to {@link #calculate} represents one complete floor plan
 * submission. The method is transactional so all graph entities are saved
 * atomically.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CalculationService {

    private final PillarRepository     pillarRepository;
    private final WallRepository       wallRepository;
    private final FoundationService    foundationService;
    private final BrickService         brickService;

    /**
     * Processes a full floor plan submission and returns material quantities.
     *
     * @param request the inbound DTO with graph data and dimension parameters
     * @return {@link CalculationResponse} containing all computed metrics
     */
    @Transactional
    public CalculationResponse calculate(CalculationRequest request) {

        log.info("Processing floor plan: {} pillars, {} walls",
                request.getPillars().size(), request.getWalls().size());

        // -----------------------------------------------------------------
        // 1. Persist Pillars (graph vertices) and build a lookup map
        //    tempId → persisted Pillar so walls can reference them.
        // -----------------------------------------------------------------
        Map<Long, Pillar> pillarMap = persistPillars(request.getPillars());

        // -----------------------------------------------------------------
        // 2. Persist Walls (graph edges), computing real-world length from
        //    the pixel distance between the two endpoint pillars.
        // -----------------------------------------------------------------
        List<Wall> walls = persistWalls(request.getWalls(), pillarMap,
                request.getScaleMetresPerPixel());

        // -----------------------------------------------------------------
        // 3. Run calculations via domain services.
        // -----------------------------------------------------------------
        double totalConcreteVolume = foundationService.calculateTotalConcreteVolume(
                walls, request.getVigaHeight(), request.getVigaWidth());

        long totalBricks = brickService.calculateTotalBricks(
                walls, request.getBrickLength(), request.getBrickHeight());

        double totalWallArea   = brickService.calculateTotalWallArea(walls);
        double totalWallLength = walls.stream().mapToDouble(Wall::getLength).sum();

        // -----------------------------------------------------------------
        // 4. Build per-wall breakdown for the results page.
        // -----------------------------------------------------------------
        List<WallSummary> wallDetails = buildWallSummaries(
                walls, request.getVigaHeight(), request.getVigaWidth(),
                request.getBrickLength(), request.getBrickHeight());

        log.info("Calculation complete — concrete: {}m³, bricks: {}",
                totalConcreteVolume, totalBricks);

        // -----------------------------------------------------------------
        // 5. Assemble and return the response.
        // -----------------------------------------------------------------
        return CalculationResponse.builder()
                .totalPillars(pillarMap.size())
                .totalWalls(walls.size())
                .totalWallLength(round(totalWallLength))
                .totalWallArea(round(totalWallArea))
                .totalConcreteVolume(round(totalConcreteVolume))
                .totalBricks(totalBricks)
                .vigaHeight(request.getVigaHeight())
                .vigaWidth(request.getVigaWidth())
                .brickLength(request.getBrickLength())
                .brickHeight(request.getBrickHeight())
                .brickSurfaceArea(round(
                        brickService.calculateBrickFaceArea(
                                request.getBrickLength(), request.getBrickHeight())))
                .wallDetails(wallDetails)
                .build();
    }

    // =====================================================================
    // Private helpers
    // =====================================================================

    /**
     * Saves all Pillar DTOs as entities and returns a map of tempId → entity.
     */
    private Map<Long, Pillar> persistPillars(List<PillarRequest> dtos) {
        return dtos.stream().collect(Collectors.toMap(
                PillarRequest::getTempId,
                dto -> pillarRepository.save(
                        Pillar.builder()
                                .x(dto.getX())
                                .y(dto.getY())
                                .label(dto.getLabel() != null ? dto.getLabel()
                                        : "P" + dto.getTempId())
                                .build())
        ));
    }

    /**
     * Resolves each WallRequest into a Wall entity.
     *
     * Wall length is derived from the Euclidean distance between the two
     * endpoint pillar coordinates, multiplied by the scale factor.
     *
     * @param dtos                list of wall DTOs from the request
     * @param pillarMap           tempId → persisted Pillar
     * @param scaleMetresPerPixel conversion factor (metres per canvas pixel)
     * @return list of persisted Wall entities
     */
    private List<Wall> persistWalls(List<WallRequest> dtos,
                                    Map<Long, Pillar> pillarMap,
                                    double scaleMetresPerPixel) {

        List<Wall> savedWalls = new ArrayList<>();

        for (WallRequest dto : dtos) {
            Pillar start = pillarMap.get(dto.getStartPillarTempId());
            Pillar end   = pillarMap.get(dto.getEndPillarTempId());

            if (start == null || end == null) {
                log.warn("Skipping wall — pillar reference not found: start={}, end={}",
                        dto.getStartPillarTempId(), dto.getEndPillarTempId());
                continue;
            }

            double pixelDistance = euclideanDistance(start, end);
            double lengthMetres  = pixelDistance * scaleMetresPerPixel;

            Wall wall = wallRepository.save(
                    Wall.builder()
                            .startPillar(start)
                            .endPillar(end)
                            .length(round(lengthMetres))
                            .height(dto.getHeight())
                            .thickness(dto.getThickness())
                            .build());

            savedWalls.add(wall);
        }

        return savedWalls;
    }

    /**
     * Builds the per-wall detail list for inclusion in the response.
     */
    private List<WallSummary> buildWallSummaries(List<Wall> walls,
                                                  double vigaHeight,
                                                  double vigaWidth,
                                                  double brickLength,
                                                  double brickHeight) {
        return walls.stream().map(wall -> WallSummary.builder()
                .wallId(wall.getId())
                .startLabel(wall.getStartPillar().getLabel())
                .endLabel(wall.getEndPillar().getLabel())
                .length(wall.getLength())
                .height(wall.getHeight())
                .thickness(wall.getThickness())
                .surfaceArea(round(wall.getSurfaceArea()))
                .concreteVolume(round(
                        foundationService.calculateWallFoundationVolume(
                                wall, vigaHeight, vigaWidth)))
                .bricksForWall(
                        brickService.calculateBricksForWall(wall, brickLength, brickHeight))
                .build()
        ).collect(Collectors.toList());
    }

    /**
     * Euclidean distance between two pillars (canvas pixels).
     */
    private double euclideanDistance(Pillar a, Pillar b) {
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    /** Rounds a value to 4 decimal places for clean output. */
    private double round(double value) {
        return Math.round(value * 10_000.0) / 10_000.0;
    }
}
