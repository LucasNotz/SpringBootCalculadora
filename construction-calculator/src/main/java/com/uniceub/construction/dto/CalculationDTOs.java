package com.uniceub.construction.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Inbound DTO — carries the entire floor plan submitted from the canvas,
 * plus the dimensional parameters needed for material calculations.
 *
 * Graph encoding:
 *   pillars  → vertex list (V)
 *   walls    → edge list   (A), each referencing two vertex IDs
 */
public class CalculationDTOs {

    // ===================================================================
    //  REQUEST
    // ===================================================================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalculationRequest {

        /** All pillars placed on the canvas (graph vertices). */
        @NotEmpty(message = "At least one pillar is required.")
        @Valid
        private List<PillarRequest> pillars;

        /** All walls drawn on the canvas (graph edges). */
        @NotEmpty(message = "At least one wall is required.")
        @Valid
        private List<WallRequest> walls;

        // --- Foundation (Viga Baldrame) parameters ---

        /** Height of the viga baldrame (strip foundation beam) in metres. */
        @NotNull @Positive
        private Double vigaHeight;

        /** Width of the viga baldrame in metres (equals wall thickness). */
        @NotNull @Positive
        private Double vigaWidth;

        // --- Brick parameters ---

        /** Individual brick length in metres. */
        @NotNull @Positive
        private Double brickLength;

        /** Individual brick height in metres. */
        @NotNull @Positive
        private Double brickHeight;

        // --- Canvas scale ---

        /**
         * Scale factor: how many metres correspond to 1 canvas pixel.
         * Example: 0.05 means 1 px = 5 cm.
         * The frontend sends this so the backend can convert pixel distances
         * to real-world metres.
         */
        @NotNull @Positive
        private Double scaleMetresPerPixel;
    }

    // -------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PillarRequest {
        /**
         * Client-assigned temporary ID used by walls to reference pillars.
         * Must be unique within a single request.
         */
        @NotNull
        private Long tempId;

        /** Canvas x-coordinate (pixels). */
        @NotNull
        private Double x;

        /** Canvas y-coordinate (pixels). */
        @NotNull
        private Double y;

        /** Optional label (e.g., "P1"). */
        private String label;
    }

    // -------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WallRequest {
        /**
         * tempId of the pillar where this wall starts (source vertex).
         */
        @NotNull
        private Long startPillarTempId;

        /**
         * tempId of the pillar where this wall ends (destination vertex).
         */
        @NotNull
        private Long endPillarTempId;

        /**
         * Wall height in metres (floor-to-ceiling).
         * Provided by the user in the sidebar form.
         */
        @NotNull @Positive
        private Double height;

        /**
         * Wall thickness in metres.
         * Provided by the user in the sidebar form.
         */
        @NotNull @Positive
        private Double thickness;
    }

    // ===================================================================
    //  RESPONSE
    // ===================================================================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalculationResponse {

        // --- Graph summary ---
        private int totalPillars;
        private int totalWalls;

        // --- Wall metrics ---
        /** Sum of all wall lengths (metres). */
        private double totalWallLength;

        /** Sum of all wall surface areas (metres²). */
        private double totalWallArea;

        // --- Foundation ---
        /**
         * Total concrete volume for the viga baldrame (m³).
         * Formula per wall: vigaWidth × vigaHeight × wallLength
         * Total = sum over all walls.
         */
        private double totalConcreteVolume;

        // --- Bricks ---
        /**
         * Total number of bricks required.
         * Formula: totalWallArea / brickSurfaceArea
         * Where brickSurfaceArea = brickLength × brickHeight
         */
        private long totalBricks;

        // --- Input echo (for results page display) ---
        private double vigaHeight;
        private double vigaWidth;
        private double brickLength;
        private double brickHeight;
        private double brickSurfaceArea;

        /** Per-wall breakdown for detailed display. */
        private List<WallSummary> wallDetails;
    }

    // -------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WallSummary {
        private Long wallId;
        private String startLabel;
        private String endLabel;
        private double length;
        private double height;
        private double thickness;
        private double surfaceArea;
        private double concreteVolume;
        private long bricksForWall;
    }
}
