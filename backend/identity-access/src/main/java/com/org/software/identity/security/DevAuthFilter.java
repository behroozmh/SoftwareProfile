package com.org.software.identity.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DevAuthFilter extends OncePerRequestFilter {

    private final String defaultUser;
    private final String defaultRoles;

    public DevAuthFilter(String defaultUser, String defaultRoles) {
        this.defaultUser = defaultUser;
        this.defaultRoles = defaultRoles;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String user = request.getHeader("X-Dev-User");
        if (user == null || user.isBlank()) {
            user = defaultUser;
        }
        String rolesHeader = request.getHeader("X-Dev-Roles");
        String rolesValue = rolesHeader == null ? defaultRoles : rolesHeader;
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (rolesValue != null && !rolesValue.isBlank()) {
            for (String role : rolesValue.split(",")) {
                String trimmed = role.trim();
                if (!trimmed.isEmpty()) {
                    String authority = trimmed.startsWith("ROLE_") ? trimmed : "ROLE_" + trimmed;
                    authorities.add(new SimpleGrantedAuthority(authority));
                }
            }
        }
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(user, "N/A", authorities);
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }
}
