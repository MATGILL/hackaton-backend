package fr.istic.hackathon.backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.logging.Logger;

@SpringBootApplication
public class BackendApplication {
    public static final String SPRING_PROFILES_ACTIVE = "${spring.profiles.active}";
    private static final Logger LOGGER = Logger.getLogger(BackendApplication.class.getName());

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

    @Bean
    ApplicationRunner applicationRunner(@Value(SPRING_PROFILES_ACTIVE) final String activeProfile) {
        return args -> LOGGER.info(() -> "==========> Spring application is running with %s profile".formatted(
                activeProfile));
    }
}
