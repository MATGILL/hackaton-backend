package fr.istic.hackathon.backend.config;

import fr.istic.hackathon.backend.security.CustomJwtAuthenticationConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static fr.istic.hackathon.backend.BackendApplication.SPRING_PROFILES_ACTIVE;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final Logger logger = Logger.getLogger(SecurityConfig.class.getName());

    @Value(SPRING_PROFILES_ACTIVE)
    private String activeProfile;

    @Bean
    SecurityFilterChain resourceServerSecurityFilterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(apiConfigurationSource()));

        http.sessionManagement(sessions -> sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.csrf(AbstractHttpConfigurer::disable);

        http.oauth2ResourceServer(oauth2Configurer ->
                oauth2Configurer.jwt(jwtConfigurer ->
                        jwtConfigurer.jwtAuthenticationConverter(customJwtAuthenticationConverter()))
        );

        http.authorizeHttpRequests(requests -> {
            // Chemins autorisés sans authentification
            final List<String> allowedPaths = Stream.of(
                    "/api/v1/**",
                    "/actuator/**",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
            ).collect(Collectors.toList());

            // En dev, on autorise aussi /error
            if ("dev".equals(activeProfile)) {
                allowedPaths.add("/error");
            }

            requests.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
            requests.requestMatchers(HttpMethod.GET, "/").permitAll();
            requests.requestMatchers(allowedPaths.toArray(String[]::new)).permitAll();
            requests.anyRequest().denyAll();
        });

        return http.build();
    }

    @Bean("customJwtAuthenticationConverter")
    public Converter<Jwt, JwtAuthenticationToken> customJwtAuthenticationConverter() {
        return new CustomJwtAuthenticationConverter();
    }

    /**
     * Configuration CORS : autorise toutes les origines (*)
     * pour GET, POST, PUT, DELETE, OPTIONS, et en-têtes basiques.
     * Si vous voulez restreindre à certaines origines, changez le setAllowedOriginPatterns.
     */
    private CorsConfigurationSource apiConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setExposedHeaders(List.of("Location"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
