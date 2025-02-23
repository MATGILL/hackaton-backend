package fr.istic.hackathon.backend.security;

import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CustomJwtAuthenticationConverter implements Converter<Jwt, JwtAuthenticationToken> {
    private final Logger LOGGER = Logger.getLogger(CustomJwtAuthenticationConverter.class.getName());

    @Override
    public JwtAuthenticationToken convert(@NotNull Jwt jwt) {
        Map<String, Collection<String>> realmAccess = jwt.getClaim("realm_access");
        Collection<String> roles = realmAccess.get("roles");
        LOGGER.log(Level.SEVERE, () -> "Roles : [" + String.join(", ", roles) + "]");

        List<SimpleGrantedAuthority> grantedAuthorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();

        // Use @PreAuthorize("hasRole('CTO')") on controller endpoint

        return new JwtAuthenticationToken(jwt, grantedAuthorities);
    }
}
