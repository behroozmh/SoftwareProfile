package com.org.software.architecture;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Dependency entities.
 */
@Repository
public interface DependencyRepository extends JpaRepository<Dependency, Long> {

    List<Dependency> findBySourceModule(String sourceModule);

    List<Dependency> findByTargetModule(String targetModule);

    List<Dependency> findByDependencyType(String dependencyType);

    List<Dependency> findBySourceModuleAndTargetModule(String sourceModule, String targetModule);
}