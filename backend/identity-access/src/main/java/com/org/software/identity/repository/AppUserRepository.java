package com.org.software.identity.repository;

import com.org.software.identity.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByUsername(String username);

    Optional<AppUser> findByExternalId(String externalId);

    List<AppUser> findAllByIsActiveTrueOrderByUsernameAsc();
}
