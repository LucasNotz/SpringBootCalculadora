package com.uniceub.construction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Residential Construction Material Calculator.
 *
 * This application models a house floor plan as a graph G=(V, A) where:
 *   - Vertices (V) → Pillars (structural corner/connection points)
 *   - Edges (A)    → Walls (connecting two pillars)
 *
 * The graph abstraction enables calculation of:
 *   - Foundation concrete volume (viga baldrame)
 *   - Total number of bricks required
 */
@SpringBootApplication
public class ConstructionCalculatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConstructionCalculatorApplication.class, args);
    }
}
