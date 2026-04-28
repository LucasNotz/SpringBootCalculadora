package com.uniceub.construction.repository;

import com.uniceub.construction.entity.Pillar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Pillar (Vertex) persistence.
 *
 * Provides standard CRUD operations for graph vertices.
 * Extended queries can be added here as the project grows.
 */
@Repository
public interface PillarRepository extends JpaRepository<Pillar, Long> {
}
