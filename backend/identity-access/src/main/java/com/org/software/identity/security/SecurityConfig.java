package com.org.software.identity.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.NimbusOpaqueTokenIntrospector;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${app.security.dev-mode:true}")
    private boolean devMode;

    @Value("${app.security.dev-default-user:dev-admin}")
    private String devDefaultUser;

    @Value("${app.security.dev-default-roles:ADMIN}")
    private String devDefaultRoles;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.deny())
                        .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'"))
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info",
                                "/actuator/prometheus", "/v3/api-docs/**",
                                "/swagger-ui/**", "/swagger-ui.html", "/v1/auth/login").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write(
                                    "{\"success\":false,\"errors\":[\"احراز هویت معتبر نیست\"]}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write(
                                    "{\"success\":false,\"errors\":[\"دسترسی کافی وجود ندارد\"]}");
                        }));

        if (devMode) {
            http.addFilterBefore(new DevAuthFilter(devDefaultUser, devDefaultRoles),
                    UsernamePasswordAuthenticationFilter.class);
        } else {
            http.oauth2ResourceServer(oauth2 -> oauth2.opaqueToken(Customizer.withDefaults()));
        }
        return http.build();
    }

    @Bean
    @ConditionalOnProperty(name = "app.security.dev-mode", havingValue = "false")
    public OpaqueTokenIntrospector opaqueTokenIntrospector(
            @Value("${spring.security.oauth2.resourceserver.opaquetoken.introspection-uri}") String introspectionUri,
            @Value("${spring.security.oauth2.resourceserver.opaquetoken.client-id}") String clientId,
            @Value("${spring.security.oauth2.resourceserver.opaquetoken.client-secret}") String clientSecret) {
        NimbusOpaqueTokenIntrospector delegate =
                new NimbusOpaqueTokenIntrospector(introspectionUri, clientId, clientSecret);
        return token -> {
            OAuth2AuthenticatedPrincipal principal = delegate.introspect(token);
            Map<String, Object> attributes = new HashMap<>(principal.getAttributes());
            Collection<GrantedAuthority> authorities = new ArrayList<>(principal.getAuthorities());
            Object rolesClaim = attributes.get("roles");
            if (rolesClaim instanceof Collection<?> roles) {
                for (Object role : roles) {
                    addRoleAuthority(authorities, String.valueOf(role));
                }
            } else if (rolesClaim != null) {
                for (String role : String.valueOf(rolesClaim).split(",")) {
                    addRoleAuthority(authorities, role.trim());
                }
            }
            Object username = attributes.get("username");
            String name = username != null ? String.valueOf(username) : principal.getName();
            return new DefaultOAuth2AuthenticatedPrincipal(name, attributes, authorities);
        };
    }

    private void addRoleAuthority(Collection<GrantedAuthority> authorities, String role) {
        if (role == null || role.isBlank()) {
            return;
        }
        String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        boolean exists = authorities.stream().anyMatch(a -> a.getAuthority().equals(authority));
        if (!exists) {
            authorities.add(new SimpleGrantedAuthority(authority));
        }
    }
}
