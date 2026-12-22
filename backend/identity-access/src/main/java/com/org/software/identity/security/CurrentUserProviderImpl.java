package com.org.software.identity.security;

import com.org.software.common.security.CurrentUserProvider;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;

@Component
public class CurrentUserProviderImpl implements CurrentUserProvider {

    @Override
    public String username() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return "system";
        }
        return authentication.getName();
    }

    @Override
    public Set<String> roles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Set<String> roles = new LinkedHashSet<>();
        if (authentication == null || !authentication.isAuthenticated()) {
            return roles;
        }
        authentication.getAuthorities().forEach(authority -> {
            String value = authority.getAuthority();
            if (value.startsWith("ROLE_")) {
                roles.add(value.substring("ROLE_".length()));
            } else if (value.startsWith("SCOPE_")) {
                roles.add(value.substring("SCOPE_".length()));
            }
        });
        return roles;
    }
}
