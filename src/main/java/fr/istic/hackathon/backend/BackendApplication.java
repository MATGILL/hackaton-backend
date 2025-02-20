package fr.istic.hackathon.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {
    public static final String SPRING_PROFILES_ACTIVE = "${spring.profiles.active}";

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
