package dev.eyad_sharkawy.triage_desk.common.security;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

/**
 * Shared {@link JwtAuthenticationConverter} configured with {@link
 * KeycloakJwtGrantedAuthoritiesConverter} so Spring Security method security
 * ({@code @PreAuthorize}) can evaluate Keycloak {@code ROLE_*} authorities across all Triage Desk
 * services.
 */
@NullMarked
public class KeycloakJwtAuthenticationConverter extends JwtAuthenticationConverter {

    public KeycloakJwtAuthenticationConverter() {
        this(null);
    }

    public KeycloakJwtAuthenticationConverter(@Nullable String clientId) {
        setJwtGrantedAuthoritiesConverter(new KeycloakJwtGrantedAuthoritiesConverter(clientId));
    }
}
