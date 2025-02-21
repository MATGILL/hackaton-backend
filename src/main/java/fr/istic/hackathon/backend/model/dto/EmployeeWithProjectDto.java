package fr.istic.hackathon.backend.model.dto;

import java.time.LocalDateTime;

/**
 * DTO for {@link fr.istic.hackathon.backend.model.EmployeeWithProject}
 */
public record EmployeeWithProjectDto(EmployeeProjectIdDto id, LocalDateTime workingStartDate,
                                     LocalDateTime workingEndDate) {
}