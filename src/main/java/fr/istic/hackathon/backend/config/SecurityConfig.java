package fr.istic.hackathon.backend.config;

import fr.istic.hackathon.backend.security.CustomJwtAuthenticationConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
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
        configureCors(http)
                .sessionManagement(sessions
                        -> sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(AbstractHttpConfigurer::disable); // Stateless (no need protection against csrf)

        // Configure jwt decoder
        http.oauth2ResourceServer(oauth2Configurer
                -> oauth2Configurer.jwt(jwtConfigurer
                -> jwtConfigurer.jwtAuthenticationConverter(customJwtAuthenticationConverter())));

        // Authorization
        http.authorizeHttpRequests(requests -> {
            final List<String> allowedPaths = Stream.of("/api/v1/**",
                    "/actuator/**",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**").collect(Collectors.toList());

            if ("dev".equals(activeProfile)) {
                allowedPaths.add("/error"); // in dev mode, we want to access to this path
            }

            requests.requestMatchers(allowedPaths.toArray(String[]::new)).permitAll();
            requests.anyRequest().denyAll();
        });

        return http.build();
    }

    @Bean("customJwtAuthenticationConverter")
    public Converter<Jwt, JwtAuthenticationToken> customJwtAuthenticationConverter() {
        return new CustomJwtAuthenticationConverter();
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
        configuration.setAllowedOriginPatterns(List.of("https://application.francecentral.cloudapp.azure.com", "https://172.189.19.214", "http://application.francecentral.cloudapp.azure.com", "http://172.189.19.214"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setExposedHeaders(List.of("Location"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
