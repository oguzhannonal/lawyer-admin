package com.example.springapi.infrastructure.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Keycloak JWT'den rolleri çıkarır ve Spring Security formatına çevirir.
 *
 * Keycloak JWT yapısı:
 * {
 *   "realm_access": {
 *     "roles": ["admin", "user"]
 *   },
 *   "resource_access": {
 *     "springapi-backend": {
 *       "roles": ["manage-blog"]
 *     }
 *   }
 * }
 *
 * Spring Security "ROLE_admin" formatını bekler.
 * Bu converter "admin" → "ROLE_admin" dönüşümünü yapar.
 */
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter defaultConverter = new JwtGrantedAuthoritiesConverter();

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
        return new JwtAuthenticationToken(jwt, authorities);
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // 1. Default converter (scope-based authorities: "SCOPE_xxx")
        Collection<GrantedAuthority> defaultAuthorities = defaultConverter.convert(jwt);
        if (defaultAuthorities != null) {
            authorities.addAll(defaultAuthorities);
        }

        // 2. Realm roles: "realm_access.roles" → ["admin", "user"]
        extractRealmRoles(jwt, authorities);

        // 3. Client roles: "resource_access.springapi-backend.roles"
        extractClientRoles(jwt, authorities);

        return authorities;
    }

    @SuppressWarnings("unchecked")
    private void extractRealmRoles(Jwt jwt, Set<GrantedAuthority> authorities) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null) return;

        Collection<String> roles = (Collection<String>) realmAccess.get("roles");
        if (roles == null) return;

        roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .forEach(authorities::add);
    }

    @SuppressWarnings("unchecked")
    private void extractClientRoles(Jwt jwt, Set<GrantedAuthority> authorities) {
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess == null) return;

        Map<String, Object> clientAccess = (Map<String, Object>) resourceAccess.get("springapi-backend");
        if (clientAccess == null) return;

        Collection<String> roles = (Collection<String>) clientAccess.get("roles");
        if (roles == null) return;

        roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .forEach(authorities::add);
    }
}
