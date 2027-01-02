package dev.eyad_sharkawy.triage_desk.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class KeycloakJwtAuthenticationConverterTest {

    @Test
    void shouldExtractRealmRolesAndScopesWithoutDuplicatingPrefix() {
        Jwt jwt =
                Jwt.withTokenValue("token")
                        .header("alg", "none")
                        .subject("user-1")
                        .claim("scope", "openid profile")
                        .claim(
                                "realm_access",
                                Map.of("roles", List.of("SUPPORT_AGENT", "ROLE_TENANT_ADMIN", " ")))
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(60))
                        .build();

        KeycloakJwtAuthenticationConverter converter = new KeycloakJwtAuthenticationConverter();
        AbstractAuthenticationToken auth = converter.convert(jwt);

        assertThat(auth).isNotNull();
        assertThat(auth.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .contains(
                        "SCOPE_openid", "SCOPE_profile", "ROLE_SUPPORT_AGENT", "ROLE_TENANT_ADMIN")
                .doesNotContain("ROLE_ROLE_TENANT_ADMIN");
    }

    @Test
    void shouldExtractResourceAccessAndTopLevelRolesWhenClientIdConfigured() {
        Jwt jwt =
                Jwt.withTokenValue("token")
                        .header("alg", "none")
                        .subject("user-2")
                        .claim("realm_access", Map.of("roles", List.of("CUSTOMER_USER")))
                        .claim(
                                "resource_access",
                                Map.of(
                                        "triage-webapp",
                                        Map.of("roles", List.of("TENANT_OWNER")),
                                        "other-client",
                                        Map.of("roles", List.of("IGNORED_ROLE"))))
                        .claim("roles", List.of("SUPPORT_AGENT"))
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(60))
                        .build();

        KeycloakJwtAuthenticationConverter converter =
                new KeycloakJwtAuthenticationConverter("triage-webapp");
        AbstractAuthenticationToken auth = converter.convert(jwt);

        assertThat(auth).isNotNull();
        assertThat(auth.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_CUSTOMER_USER", "ROLE_TENANT_OWNER", "ROLE_SUPPORT_AGENT")
                .doesNotContain("ROLE_IGNORED_ROLE");
    }

    @Test
    void shouldHandleMissingOrMalformedRoleClaimsSafely() {
        Jwt jwt =
                Jwt.withTokenValue("token")
                        .header("alg", "none")
                        .subject("user-3")
                        .claim("realm_access", "not-a-map")
                        .claim("resource_access", Map.of("triage-webapp", "not-a-map"))
                        .claim("roles", "not-a-collection")
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(60))
                        .build();

        KeycloakJwtAuthenticationConverter converter =
                new KeycloakJwtAuthenticationConverter("triage-webapp");
        AbstractAuthenticationToken auth = converter.convert(jwt);

        assertThat(auth).isNotNull();
        assertThat(auth.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .noneMatch(authority -> authority.startsWith("ROLE_"));
    }
}
