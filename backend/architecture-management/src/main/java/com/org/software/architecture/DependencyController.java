package com.org.software.architecture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/dependency")
public class DependencyController {

    @Autowired
    private DependencyService dependencyService;

    @PostMapping("/create")
    public ResponseEntity<Dependency> createDependency(@RequestParam String sourceModule,
                                                       @RequestParam String targetModule,
                                                       @RequestParam String dependencyType,
                                                       @RequestParam(required = false) String description) {
        Dependency dependency = dependencyService.createDependency(sourceModule, targetModule, dependencyType, description);
        return ResponseEntity.ok(dependency);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Dependency> updateDependency(@PathVariable Long id,
                                                       @RequestParam String sourceModule,
                                                       @RequestParam String targetModule,
                                                       @RequestParam String dependencyType,
                                                       @RequestParam(required = false) String description) {
        Dependency dependency = dependencyService.updateDependency(id, sourceModule, targetModule, dependencyType, description);
        if (dependency == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dependency);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Dependency>> getAllDependencies() {
        List<Dependency> dependencies = dependencyService.getAllDependencies();
        return ResponseEntity.ok(dependencies);
    }

    @GetMapping("/source/{sourceModule}")
    public ResponseEntity<List<Dependency>> getDependenciesBySourceModule(@PathVariable String sourceModule) {
        List<Dependency> dependencies = dependencyService.getDependenciesBySourceModule(sourceModule);
        return ResponseEntity.ok(dependencies);
    }

    @GetMapping("/target/{targetModule}")
    public ResponseEntity<List<Dependency>> getDependenciesByTargetModule(@PathVariable String targetModule) {
        List<Dependency> dependencies = dependencyService.getDependenciesByTargetModule(targetModule);
        return ResponseEntity.ok(dependencies);
    }

    @GetMapping("/type/{dependencyType}")
    public ResponseEntity<List<Dependency>> getDependenciesByType(@PathVariable String dependencyType) {
        List<Dependency> dependencies = dependencyService.getDependenciesByType(dependencyType);
        return ResponseEntity.ok(dependencies);
    }

    @GetMapping("/between/{sourceModule}/{targetModule}")
    public ResponseEntity<List<Dependency>> getDependenciesBetweenModules(@PathVariable String sourceModule,
                                                                        @PathVariable String targetModule) {
        List<Dependency> dependencies = dependencyService.getDependenciesBetweenModules(sourceModule, targetModule);
        return ResponseEntity.ok(dependencies);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dependency> getDependencyById(@PathVariable Long id) {
        Dependency dependency = dependencyService.getDependencyById(id);
        if (dependency == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dependency);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteDependency(@PathVariable Long id) {
        dependencyService.deleteDependency(id);
        return ResponseEntity.ok().build();
    }
}