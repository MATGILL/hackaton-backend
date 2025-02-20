package fr.istic.hackathon.backend.model.dto.query;

import fr.istic.hackathon.backend.model.ExperienceType;

import java.time.LocalDateTime;
import java.util.List;

public record TemplateQueryDto(
        Long id,
        String name,
        ExperienceType minExpectedExperience,
        LocalDateTime startDate,
        LocalDateTime endDate,
        List<String> skills
) {
}
