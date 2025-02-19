package fr.istic.hackathon.backend.model.dto;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link fr.istic.hackathon.backend.model.ProfileEmployee}
 */
public record ProfileEmployeeDto(
        Long id,
        String firstName,
        String lastName,
        String mail,
        List<String> skillKeywords,
        Integer experienceYears,
        String siteName) implements Serializable {
}