package fr.istic.hackathon.backend.model.dto;

import java.util.List;

public record EmployeePageDto(
        List<ProfileEmployeeDto> employees,
        Long totalElements
) {
}
