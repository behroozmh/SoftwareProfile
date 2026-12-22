package com.org.software.architecture;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Module entities.
 */
@Repository
public interface ModuleRepository extends JpaRepository<Module, Long> {

    List<Module> findByArchitectureId(Long architectureId);

    List<Module> findByStatus(String status);
}