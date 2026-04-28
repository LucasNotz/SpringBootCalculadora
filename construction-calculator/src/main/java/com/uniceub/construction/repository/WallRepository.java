package com.uniceub.construction.repository;

import com.uniceub.construction.entity.Wall;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Wall (Edge) persistence.
 *
 * Provides standard CRUD operations for graph edges.
 */
@Repository
public interface WallRepository extends JpaRepository<Wall, Long> {
}
