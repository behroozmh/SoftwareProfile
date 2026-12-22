package com.org.software.architecture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/architecture")
public class ArchitectureController {

    @Autowired
    private ArchitectureService architectureService;

    @PostMapping("/create")
    public ResponseEntity<Architecture> createArchitecture(@RequestParam String title,
                                                         @RequestParam(required = false) String description,
                                                         @RequestParam String status) {
        Architecture architecture = architectureService.createArchitecture(title, description, status);
        return ResponseEntity.ok(architecture);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Architecture> updateArchitecture(@PathVariable Long id,
                                                         @RequestParam String title,
                                                         @RequestParam(required = false) String description,
                                                         @RequestParam String status) {
        Architecture architecture = architectureService.updateArchitecture(id, title, description, status);
        if (architecture == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(architecture);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Architecture>> getAllArchitectures() {
        List<Architecture> architectures = architectureService.getAllArchitectures();
        return ResponseEntity.ok(architectures);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Architecture>> getArchitecturesByStatus(@PathVariable String status) {
        List<Architecture> architectures = architectureService.getArchitecturesByStatus(status);
        return ResponseEntity.ok(architectures);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Architecture> getArchitectureById(@PathVariable Long id) {
        Architecture architecture = architectureService.getArchitectureById(id);
        if (architecture == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(architecture);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteArchitecture(@PathVariable Long id) {
        architectureService.deleteArchitecture(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{architectureId}/modules/create")
    public ResponseEntity<Module> createModule(@PathVariable Long architectureId,
                                               @RequestParam String name,
                                               @RequestParam(required = false) String description,
                                               @RequestParam(required = false) String technologyStack,
                                               @RequestParam String status) {
        Module module = architectureService.createModule(name, description, technologyStack, status, architectureId);
        if (module == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(module);
    }

    @GetMapping("/{architectureId}/modules")
    public ResponseEntity<List<Module>> getModulesByArchitecture(@PathVariable Long architectureId) {
        List<Module> modules = architectureService.getModulesByArchitecture(architectureId);
        if (modules == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(modules);
    }
}