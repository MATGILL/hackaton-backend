package fr.istic.hackathon.backend.model.dto;

import java.time.LocalDateTime;

/**
 * DTO for {@link fr.istic.hackathon.backend.model.Project}
 */
public record ProjectDto(
        Long id,
        String name,
        LocalDateTime startDate,
        LocalDateTime endDate) {
}