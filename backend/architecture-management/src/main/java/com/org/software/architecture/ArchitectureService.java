package com.org.software.architecture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service layer for Architecture management.
 */
@Service
public class ArchitectureService {

    @Autowired
    private ArchitectureRepository architectureRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    public Architecture createArchitecture(String title, String description, String status) {
        Architecture architecture = new Architecture();
        architecture.setTitle(title);
        architecture.setDescription(description);
        architecture.setStatus(status);
        architecture.setCreatedDate(LocalDate.now());
        architecture.setLastModifiedDate(LocalDate.now());
        return architectureRepository.save(architecture);
    }

    public Architecture updateArchitecture(Long id, String title, String description, String status) {
        Optional<Architecture> optional = architectureRepository.findById(id);
        if (optional.isPresent()) {
            Architecture architecture = optional.get();
            architecture.setTitle(title);
            architecture.setDescription(description);
            architecture.setStatus(status);
            architecture.setLastModifiedDate(LocalDate.now());
            return architectureRepository.save(architecture);
        }
        return null;
    }

    public List<Architecture> getAllArchitectures() {
        return architectureRepository.findAll();
    }

    public List<Architecture> getArchitecturesByStatus(String status) {
        return architectureRepository.findByStatus(status);
    }

    public Architecture getArchitectureById(Long id) {
        return architectureRepository.findById(id).orElse(null);
    }

    public void deleteArchitecture(Long id) {
        architectureRepository.deleteById(id);
    }

    public Module createModule(String name, String description, String technologyStack, String status, Long architectureId) {
        Architecture architecture = architectureRepository.findById(architectureId).orElse(null);
        if (architecture == null) return null;

        Module module = new Module();
        module.setName(name);
        module.setDescription(description);
        module.setTechnologyStack(technologyStack);
        module.setStatus(status);
        module.setCreatedDate(LocalDate.now());
        module.setArchitecture(architecture);
        return moduleRepository.save(module);
    }

    public List<Module> getModulesByArchitecture(Long architectureId) {
        Architecture architecture = architectureRepository.findById(architectureId).orElse(null);
        if (architecture == null) return null;
        return architecture.getModules() == null ? List.of() : List.copyOf(architecture.getModules());
    }
}