package com.uniceub.construction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a Vertex (V) in the floor plan graph G=(V, A).
 *
 * A Pillar is a structural point (column or corner) on the floor plan.
 * Its (x, y) coordinates correspond to the canvas pixel position,
 * which is later converted to real-world measurements during calculation.
 */
@Entity
@Table(name = "pillars")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pillar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * X-coordinate on the canvas (pixels).
     * Used to calculate wall length via Euclidean distance.
     */
    @NotNull
    @Column(nullable = false)
    private Double x;

    /**
     * Y-coordinate on the canvas (pixels).
     * Used to calculate wall length via Euclidean distance.
     */
    @NotNull
    @Column(nullable = false)
    private Double y;

    /**
     * Optional label for the pillar (e.g., "P1", "P2").
     */
    @Column(length = 50)
    private String label;
}
