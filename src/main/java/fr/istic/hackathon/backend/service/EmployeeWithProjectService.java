package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EmployeeWithProjectService {

    EmployeeWithProjectDto addEmployeeToProject(Long projectId, Long employeeId, Optional<LocalDateTime> start, Optional<LocalDateTime> end);

    void addEmployeeToProject(EmployeeWithProjectDto employeeWithProjectDto);

    void removeEmployeeToProject(Long projectId, Long employeeId);

    List<ProfileEmployeeDto> listEmployeeInProject(Long projectId);

}
