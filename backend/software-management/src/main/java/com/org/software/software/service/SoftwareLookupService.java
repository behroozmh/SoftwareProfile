package com.org.software.software.service;

import com.org.software.common.exception.ResourceNotFoundException;
import com.org.software.software.entity.Software;
import com.org.software.software.repository.SoftwareRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SoftwareLookupService {

    private final SoftwareRepository softwareRepository;

    public SoftwareLookupService(SoftwareRepository softwareRepository) {
        this.softwareRepository = softwareRepository;
    }

    @Transactional(readOnly = true)
    public Software requireActive(UUID id) {
        return softwareRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Software", id));
    }

    @Transactional(readOnly = true)
    public boolean existsActive(UUID id) {
        return softwareRepository.existsByIdAndIsActiveTrue(id);
    }
}
