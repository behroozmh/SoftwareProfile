package com.org.software.architecture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for Dependency management.
 */
@Service
public class DependencyService {

    @Autowired
    private DependencyRepository dependencyRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    public Dependency createDependency(String sourceModule, String targetModule,
                                       String dependencyType, String description) {
        Dependency dependency = new Dependency();
        dependency.setSourceModule(sourceModule);
        dependency.setTargetModule(targetModule);
        dependency.setDependencyType(dependencyType);
        dependency.setDescription(description);
        dependency.setCreatedDate(LocalDate.now());
        return dependencyRepository.save(dependency);
    }

    /**
     * Get the dependency graph starting from a given module.
     * Returns a map of module -> list of modules it depends on.
     */
    public Map<String, List<String>> getDependencyGraph(String startModule) {
        List<Dependency> allDeps = dependencyRepository.findAll();
        
        // Build adjacency list: source -> [targets]
        Map<String, List<String>> graph = new HashMap<>();
        for (Dependency dep : allDeps) {
            graph.computeIfAbsent(dep.getSourceModule(), k -> new ArrayList<>())
                 .add(dep.getTargetModule());
        }
        
        // DFS traversal to find all reachable modules from startModule
        Set<String> visited = new HashSet<>();
        Deque<String> stack = new ArrayDeque<>();
        
        if (graph.containsKey(startModule)) {
            stack.push(startModule);
        }
        
        while (!stack.isEmpty()) {
            String current = stack.pop();
            if (!visited.contains(current)) {
                visited.add(current);
                if (graph.containsKey(current)) {
                    for (String neighbor : graph.get(current)) {
                        if (!visited.contains(neighbor)) {
                            stack.push(neighbor);
                        }
                    }
                }
            }
        }
        
        // Return the subgraph reachable from startModule
        Map<String, List<String>> reachableGraph = new HashMap<>();
        for (Dependency dep : allDeps) {
            if (visited.contains(dep.getSourceModule()) && visited.contains(dep.getTargetModule())) {
                reachableGraph.computeIfAbsent(dep.getSourceModule(), k -> new ArrayList<>())
                        .add(dep.getTargetModule());
            }
        }
        
        return reachableGraph;
    }

    public Dependency updateDependency(Long id, String sourceModule, String targetModule,
                                       String dependencyType, String description) {
        Optional<Dependency> optional = dependencyRepository.findById(id);
        if (optional.isPresent()) {
            Dependency dependency = optional.get();
            dependency.setSourceModule(sourceModule);
            dependency.setTargetModule(targetModule);
            dependency.setDependencyType(dependencyType);
            dependency.setDescription(description);
            return dependencyRepository.save(dependency);
        }
        return null;
    }

    public List<Dependency> getAllDependencies() {
        return dependencyRepository.findAll();
    }

    public List<Dependency> getDependenciesBySourceModule(String sourceModule) {
        return dependencyRepository.findBySourceModule(sourceModule);
    }

    public List<Dependency> getDependenciesByTargetModule(String targetModule) {
        return dependencyRepository.findByTargetModule(targetModule);
    }

    public List<Dependency> getDependenciesByType(String dependencyType) {
        return dependencyRepository.findByDependencyType(dependencyType);
    }

    public Dependency getDependencyById(Long id) {
        return dependencyRepository.findById(id).orElse(null);
    }

    public void deleteDependency(Long id) {
        dependencyRepository.deleteById(id);
    }

    public List<Dependency> getDependenciesBetweenModules(String source, String target) {
        return dependencyRepository.findBySourceModuleAndTargetModule(source, target);
    }
}