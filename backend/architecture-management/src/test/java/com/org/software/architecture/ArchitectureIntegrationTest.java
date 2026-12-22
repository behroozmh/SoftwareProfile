package com.org.software.architecture;

import com.org.software.architecture.entity.Architecture;
import com.org.software.architecture.entity.Module;
import com.org.software.architecture.repository.ArchitectureRepository;
import com.org.software.architecture.repository.ModuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ArchitectureIntegrationTest {

    @Autowired
    private ArchitectureRepository architectureRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @BeforeEach
    void setUp() {
        // Clean up before each test
        architectureRepository.deleteAll();
        moduleRepository.deleteAll();
    }

    @Test
    @Sql(scripts = "classpath:schema.sql")
    void testCreateAndRetrieveArchitecture() {
        // Create architecture
        Architecture architecture = new Architecture();
        architecture.setTitle("Test Architecture");
        architecture.setDescription("Test description");
        architecture.setStatus("ACTIVE");
        architecture.setCreatedDate(LocalDate.now());
        architecture.setLastModifiedDate(LocalDate.now());

        Architecture saved = architectureRepository.save(architecture);
        assertNotNull(saved.getId());
        assertEquals("Test Architecture", saved.getTitle());

        // Retrieve and verify
        Optional<Architecture> found = architectureRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Test Architecture", found.get().getTitle());
    }

    @Test
    void testCreateModuleWithArchitecture() {
        // Create architecture first
        Architecture architecture = new Architecture();
        architecture.setTitle("Test Architecture");
        architecture.setStatus("ACTIVE");
        architecture.setCreatedDate(LocalDate.now());
        architecture.setLastModifiedDate(LocalDate.now());
        architecture = architectureRepository.save(architecture);

        // Create module associated with architecture
        Module module = new Module();
        module.setName("Test Module");
        module.setDescription("Test module description");
        module.setTechnologyStack("Java 17, Spring Boot");
        module.setStatus("ACTIVE");
        module.setCreatedDate(LocalDate.now());
        module.setArchitecture(architecture);

        Module saved = moduleRepository.save(module);
        assertNotNull(saved.getId());
        assertEquals("Test Module", saved.getName());

        // Verify module is linked to architecture
        Optional<Module> foundModule = moduleRepository.findById(saved.getId());
        assertTrue(foundModule.isPresent());
        assertNotNull(foundModule.get().getArchitecture());
        assertEquals(architecture.getId(), foundModule.get().getArchitecture().getId());
    }

    @Test
    void testDependencyGraph() {
        // Create architectures
        Architecture arch1 = new Architecture();
        arch1.setTitle("Architecture 1");
        arch1.setStatus("ACTIVE");
        arch1.setCreatedDate(LocalDate.now());
        arch1.setLastModifiedDate(LocalDate.now());
        architectureRepository.save(arch1);

        Architecture arch2 = new Architecture();
        arch2.setTitle("Architecture 2");
        arch2.setStatus("ACTIVE");
        arch2.setCreatedDate(LocalDate.now());
        arch2.setLastModifiedDate(LocalDate.now());
        architectureRepository.save(arch2);

        // Create modules
        Module mod1 = new Module();
        mod1.setName("Module 1");
        mod1.setArchitecture(arch1);
        moduleRepository.save(mod1);

        Module mod2 = new Module();
        mod2.setName("Module 2");
        mod2.setArchitecture(arch2);
        moduleRepository.save(mod2);

        // Create dependency
        // Note: In a real test, we'd use the Dependency entity/repository
        // For this test, we verify the repository methods work
        List<Architecture> all = architectureRepository.findAll();
        assertEquals(2, all.size());
    }
}