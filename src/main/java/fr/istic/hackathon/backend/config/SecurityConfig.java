package fr.istic.hackathon.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static fr.istic.hackathon.backend.BackendApplication.SPRING_PROFILES_ACTIVE;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final Logger logger = Logger.getLogger(SecurityConfig.class.getName());
    @Value(SPRING_PROFILES_ACTIVE)
    private String activeProfile;


    @Bean
    SecurityFilterChain resourceServerSecurityFilterChain(HttpSecurity http) throws Exception {

        // Configure jwt decoder
        http.oauth2ResourceServer(oauth2Configurer -> oauth2Configurer.jwt(jwtConfigurer -> jwtConfigurer.jwtAuthenticationConverter(jwt -> {
            Map<String, Collection<String>> realmAccess = jwt.getClaim("realm_access");
            Collection<String> roles = realmAccess.get("roles");
            logger.log(Level.INFO, "Roles : [" + String.join(", ", roles) + "]");

            List<SimpleGrantedAuthority> grantedAuthorities = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();

            // Use @PreAuthorize("hasRole('CTO')") on controller endpoint

            return new JwtAuthenticationToken(jwt, grantedAuthorities);
        })));

        // Stateless (no need protection against csrf)
        configureCors(http)
                .sessionManagement(sessions
                        -> sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(AbstractHttpConfigurer::disable);

        // Authorization
        http.authorizeHttpRequests(requests -> {
            requests.requestMatchers("/api/v1/**",
                    "/actuator/**",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**").permitAll();
            requests.anyRequest().denyAll();
        });

        return http.build();
    }

    // disabling cors when using dev
    private HttpSecurity configureCors(HttpSecurity http) throws Exception {
        if ("dev".equals(activeProfile)) {
            http.cors(cors -> cors.configurationSource(apiConfigurationSource()));
        }
        return http;
    }

    private CorsConfigurationSource apiConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setExposedHeaders(List.of("Location"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
