package com.uniceub.construction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents an Edge (A) in the floor plan graph G=(V, A).
 *
 * A Wall connects two Pillars (startPillar → endPillar), satisfying the
 * graph edge abstraction. It carries physical attributes needed for
 * material quantity estimation.
 *
 * Relationships:
 *   - startPillar : source vertex of the edge
 *   - endPillar   : destination vertex of the edge
 *
 * Physical attributes:
 *   - length    : horizontal span of the wall (metres)
 *   - height    : vertical span of the wall (metres)
 *   - thickness : wall thickness / width (metres), also used as the
 *                 viga baldrame (strip foundation beam) width
 */
@Entity
@Table(name = "walls")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Wall {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Source vertex of this edge (start pillar of the wall).
     */
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "start_pillar_id", nullable = false)
    private Pillar startPillar;

    /**
     * Destination vertex of this edge (end pillar of the wall).
     */
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "end_pillar_id", nullable = false)
    private Pillar endPillar;

    /**
     * Length of the wall in metres.
     * Derived from the Euclidean distance between startPillar and endPillar,
     * scaled by the canvas-to-real-world ratio supplied by the frontend.
     */
    @NotNull
    @Positive
    @Column(nullable = false)
    private Double length;

    /**
     * Height of the wall in metres (floor-to-ceiling).
     */
    @NotNull
    @Positive
    @Column(nullable = false)
    private Double height;

    /**
     * Thickness (width) of the wall in metres.
     * This same dimension is used as the width of the viga baldrame.
     */
    @NotNull
    @Positive
    @Column(nullable = false)
    private Double thickness;

    // ---------------------------------------------------------------
    // Derived helpers (not persisted)
    // ---------------------------------------------------------------

    /**
     * Returns the lateral surface area of this wall: length × height.
     * Doors and windows are intentionally excluded (simplification).
     */
    @Transient
    public double getSurfaceArea() {
        return length * height;
    }
}
