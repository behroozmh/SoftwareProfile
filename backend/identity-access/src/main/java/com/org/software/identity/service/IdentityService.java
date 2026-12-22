package com.org.software.identity.service;

import com.org.software.audit.service.AuditService;
import com.org.software.common.exception.BadRequestException;
import com.org.software.common.exception.ConflictException;
import com.org.software.common.exception.ResourceNotFoundException;
import com.org.software.common.security.CurrentUserProvider;
import com.org.software.identity.dto.IdentityDtos.AccessGrantRequest;
import com.org.software.identity.dto.IdentityDtos.AccessResponse;
import com.org.software.identity.dto.IdentityDtos.LoginRequest;
import com.org.software.identity.dto.IdentityDtos.RoleRequest;
import com.org.software.identity.dto.IdentityDtos.RoleResponse;
import com.org.software.identity.dto.IdentityDtos.UserResponse;
import com.org.software.identity.entity.AppUser;
import com.org.software.identity.entity.Role;
import com.org.software.identity.entity.SoftwareAccess;
import com.org.software.identity.entity.UserRole;
import com.org.software.identity.repository.AppUserRepository;
import com.org.software.identity.repository.RoleRepository;
import com.org.software.identity.repository.SoftwareAccessRepository;
import com.org.software.identity.repository.UserRoleRepository;
import com.org.software.software.service.SoftwareLookupService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class IdentityService {

    private static final Set<String> ACCESS_LEVELS = Set.of("READ", "WRITE", "ADMIN");

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final SoftwareAccessRepository softwareAccessRepository;
    private final CurrentUserProvider currentUserProvider;
    private final SoftwareLookupService softwareLookupService;
    private final AuditService auditService;
    private final ObjectProvider<OpaqueTokenIntrospector> introspectorProvider;

    @Value("${app.security.dev-mode:true}")
    private boolean devMode;

    public IdentityService(AppUserRepository userRepository, RoleRepository roleRepository,
                           UserRoleRepository userRoleRepository, SoftwareAccessRepository softwareAccessRepository,
                           CurrentUserProvider currentUserProvider, SoftwareLookupService softwareLookupService,
                           AuditService auditService, ObjectProvider<OpaqueTokenIntrospector> introspectorProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.softwareAccessRepository = softwareAccessRepository;
        this.currentUserProvider = currentUserProvider;
        this.softwareLookupService = softwareLookupService;
        this.auditService = auditService;
        this.introspectorProvider = introspectorProvider;
    }

    @Transactional
    public UserResponse currentUser() {
        String username = currentUserProvider.username();
        AppUser user = findOrCreateUser(username, username);
        Set<String> roles = new LinkedHashSet<>(roleCodesForUser(user.getId()));
        roles.addAll(currentUserProvider.roles());
        return toUserResponse(user, roles);
    }

    @Transactional
    public UserResponse login(LoginRequest request) {
        if (devMode) {
            String username = request != null && request.username() != null && !request.username().isBlank()
                    ? request.username()
                    : (request != null && request.token() != null && !request.token().isBlank()
                    ? request.token() : currentUserProvider.username());
            AppUser user = findOrCreateUser(username, username);
            Set<String> roles = new LinkedHashSet<>(roleCodesForUser(user.getId()));
            if (username.equals(currentUserProvider.username())) {
                roles.addAll(currentUserProvider.roles());
            }
            if (roles.isEmpty()) {
                roles.add("VIEWER");
            }
            return toUserResponse(user, roles);
        }
        if (request == null || request.token() == null || request.token().isBlank()) {
            throw new BadRequestException("توکن SSO الزامی است");
        }
        OpaqueTokenIntrospector introspector = introspectorProvider.getObject();
        try {
            OAuth2AuthenticatedPrincipal principal = introspector.introspect(request.token());
            String username = principal.getName();
            AppUser user = findOrCreateUser(username, username);
            Set<String> roles = new LinkedHashSet<>(roleCodesForUser(user.getId()));
            for (GrantedAuthority authority : principal.getAuthorities()) {
                String value = authority.getAuthority();
                if (value.startsWith("ROLE_")) {
                    roles.add(value.substring("ROLE_".length()));
                }
            }
            return toUserResponse(user, roles);
        } catch (BadCredentialsException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadCredentialsException("اعتبارسنجی توکن SSO ناموفق بود", ex);
        }
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAllByIsActiveTrueOrderByUsernameAsc().stream()
                .map(user -> toUserResponse(user, roleCodesForUser(user.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> listRoles() {
        return roleRepository.findAllByIsActiveTrueOrderByCodeAsc().stream().map(this::toRoleResponse).toList();
    }

    @Transactional
    public RoleResponse createRole(RoleRequest request) {
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if (roleRepository.existsByCode(code)) {
            throw new ConflictException("نقش با کد " + code + " قبلاً تعریف شده است");
        }
        Role role = new Role();
        role.setCode(code);
        role.setNameFa(request.nameFa());
        role.setDescription(request.description());
        role.setIsActive(true);
        role.setCreatedBy(currentUserProvider.username());
        role.setLastModifiedBy(currentUserProvider.username());
        Role saved = roleRepository.save(role);
        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("code", code);
        newValues.put("nameFa", saved.getNameFa());
        auditService.record("Role", saved.getId(), "INSERT", null, newValues);
        return toRoleResponse(saved);
    }

    @Transactional
    public List<AccessResponse> grantAccess(UUID softwareId, List<AccessGrantRequest> grants) {
        softwareLookupService.requireActive(softwareId);
        List<AccessResponse> responses = grants.stream().map(grant -> {
            AppUser user = userRepository.findById(grant.userId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", grant.userId()));
            String level = grant.accessLevel().trim().toUpperCase(Locale.ROOT);
            if (!ACCESS_LEVELS.contains(level)) {
                throw new BadRequestException("سطح دسترسی نامعتبر است: " + grant.accessLevel());
            }
            SoftwareAccess access = softwareAccessRepository.findBySoftwareIdAndUserId(softwareId, user.getId())
                    .orElseGet(() -> {
                        SoftwareAccess created = new SoftwareAccess();
                        created.setSoftwareId(softwareId);
                        created.setUserId(user.getId());
                        created.setCreatedBy(currentUserProvider.username());
                        return created;
                    });
            access.setAccessLevel(level);
            access.setLastModifiedBy(currentUserProvider.username());
            SoftwareAccess saved = softwareAccessRepository.save(access);
            return new AccessResponse(saved.getId(), saved.getSoftwareId(), saved.getUserId(), user.getUsername(),
                    saved.getAccessLevel());
        }).toList();
        auditService.record("SoftwareAccess", softwareId, "UPDATE", null, responses);
        return responses;
    }

    private AppUser findOrCreateUser(String username, String externalId) {
        return userRepository.findByUsername(username)
                .orElseGet(() -> userRepository.findByExternalId(externalId)
                        .orElseGet(() -> {
                            AppUser user = new AppUser();
                            user.setUsername(username);
                            user.setDisplayName(username);
                            user.setExternalId(externalId);
                            user.setIsActive(true);
                            user.setCreatedBy(username);
                            user.setLastModifiedBy(username);
                            return userRepository.save(user);
                        }));
    }

    private Set<String> roleCodesForUser(UUID userId) {
        Set<String> codes = new LinkedHashSet<>();
        for (UserRole userRole : userRoleRepository.findByUserId(userId)) {
            roleRepository.findById(userRole.getRoleId()).ifPresent(role -> codes.add(role.getCode()));
        }
        return codes;
    }

    private UserResponse toUserResponse(AppUser user, Set<String> roles) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getDisplayName(),
                user.getIsActive(), roles);
    }

    private RoleResponse toRoleResponse(Role role) {
        return new RoleResponse(role.getId(), role.getCode(), role.getNameFa(), role.getDescription(),
                role.getIsActive());
    }
}
