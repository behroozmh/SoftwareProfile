package com.org.software.architecture;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Architecture entities.
 */
@Repository
public interface ArchitectureRepository extends JpaRepository<Architecture, Long> {

    Optional<Architecture> findByTitle(String title);

    java.util.List<Architecture> findByStatus(String status);
}