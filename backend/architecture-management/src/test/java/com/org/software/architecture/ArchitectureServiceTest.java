package com.org.software.architecture;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArchitectureServiceTest {

    @Mock
    private ArchitectureRepository architectureRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private ArchitectureService architectureService;

    @Test
    void createArchitectureSetsFieldsAndSaves() {
        when(architectureRepository.save(any(Architecture.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Architecture created = architectureService.createArchitecture("Title", "Desc", "ACTIVE");

        assertThat(created.getTitle()).isEqualTo("Title");
        assertThat(created.getDescription()).isEqualTo("Desc");
        assertThat(created.getStatus()).isEqualTo("ACTIVE");
        assertThat(created.getCreatedDate()).isNotNull();
        verify(architectureRepository).save(any(Architecture.class));
    }

    @Test
    void updateArchitectureUpdatesExistingEntity() {
        Architecture existing = new Architecture();
        existing.setId(1L);
        existing.setTitle("Old");
        when(architectureRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(architectureRepository.save(existing)).thenReturn(existing);

        Architecture updated = architectureService.updateArchitecture(1L, "New", "New Desc", "INACTIVE");

        assertThat(updated).isNotNull();
        assertThat(updated.getTitle()).isEqualTo("New");
        assertThat(updated.getDescription()).isEqualTo("New Desc");
        assertThat(updated.getStatus()).isEqualTo("INACTIVE");
    }

    @Test
    void updateArchitectureReturnsNullWhenMissing() {
        when(architectureRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(architectureService.updateArchitecture(99L, "x", "y", "z")).isNull();
    }

    @Test
    void getArchitecturesByStatusDelegatesToRepository() {
        Architecture architecture = new Architecture();
        architecture.setTitle("A");
        when(architectureRepository.findByStatus("ACTIVE")).thenReturn(List.of(architecture));

        assertThat(architectureService.getArchitecturesByStatus("ACTIVE")).hasSize(1);
    }

    @Test
    void createModuleLinksToArchitecture() {
        Architecture architecture = new Architecture();
        architecture.setId(10L);
        when(architectureRepository.findById(10L)).thenReturn(Optional.of(architecture));
        when(moduleRepository.save(any(Module.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Module module = architectureService.createModule("Mod", "Desc", "Java", "ACTIVE", 10L);

        assertThat(module).isNotNull();
        assertThat(module.getName()).isEqualTo("Mod");
        assertThat(module.getArchitecture()).isSameAs(architecture);
    }

    @Test
    void getModulesByArchitectureReturnsList() {
        Architecture architecture = new Architecture();
        Module module = new Module();
        module.setName("M1");
        architecture.setModules(java.util.Set.of(module));
        when(architectureRepository.findById(10L)).thenReturn(Optional.of(architecture));

        List<Module> modules = architectureService.getModulesByArchitecture(10L);
        assertThat(modules).hasSize(1);
        assertThat(modules.get(0).getName()).isEqualTo("M1");
    }

    @Test
    void deleteArchitectureDelegatesToRepository() {
        architectureService.deleteArchitecture(5L);
        verify(architectureRepository).deleteById(5L);
    }
}
