package dev.eyad_sharkawy.triage_desk.common.security;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

/**
 * Extracts Spring Security {@code ROLE_*} authorities from Keycloak JWT claims ({@code
 * realm_access.roles}, optional {@code resource_access.<clientId>.roles}, and top-level {@code
 * roles}) while preserving standard {@code SCOPE_*} authorities.
 */
@NullMarked
public class KeycloakJwtGrantedAuthoritiesConverter
        implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final String REALM_ACCESS_CLAIM = "realm_access";
    private static final String RESOURCE_ACCESS_CLAIM = "resource_access";
    private static final String ROLES_CLAIM = "roles";
    private static final String ROLE_PREFIX = "ROLE_";

    private final JwtGrantedAuthoritiesConverter delegate = new JwtGrantedAuthoritiesConverter();
    private final @Nullable String clientId;

    public KeycloakJwtGrantedAuthoritiesConverter() {
        this(null);
    }

    public KeycloakJwtGrantedAuthoritiesConverter(@Nullable String clientId) {
        this.clientId = clientId != null && !clientId.isBlank() ? clientId.trim() : null;
    }

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>(delegate.convert(jwt));
        extractRealmRoles(jwt, authorities);
        extractResourceRoles(jwt, authorities);
        extractTopLevelRoles(jwt, authorities);
        return authorities;
    }

    private void extractRealmRoles(Jwt jwt, Set<GrantedAuthority> authorities) {
        Object realmAccess = jwt.getClaim(REALM_ACCESS_CLAIM);
        if (realmAccess instanceof Map<?, ?> realmMap) {
            addRoles(realmMap.get(ROLES_CLAIM), authorities);
        }
    }

    private void extractResourceRoles(Jwt jwt, Set<GrantedAuthority> authorities) {
        if (clientId == null) {
            return;
        }
        Object resourceAccess = jwt.getClaim(RESOURCE_ACCESS_CLAIM);
        if (resourceAccess instanceof Map<?, ?> resourceMap
                && resourceMap.get(clientId) instanceof Map<?, ?> clientMap) {
            addRoles(clientMap.get(ROLES_CLAIM), authorities);
        }
    }

    private void extractTopLevelRoles(Jwt jwt, Set<GrantedAuthority> authorities) {
        addRoles(jwt.getClaim(ROLES_CLAIM), authorities);
    }

    private void addRoles(@Nullable Object rawRoles, Set<GrantedAuthority> authorities) {
        if (!(rawRoles instanceof Collection<?> roleCollection)) {
            return;
        }
        for (Object rawRole : roleCollection) {
            if (rawRole instanceof String role && !role.isBlank()) {
                String normalized = role.trim();
                String authority =
                        normalized.startsWith(ROLE_PREFIX) ? normalized : ROLE_PREFIX + normalized;
                authorities.add(new SimpleGrantedAuthority(authority));
            }
        }
    }
}
