package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;

import java.util.List;

public interface EmployeeWithProjectService {

    void addEmployeeToProject(EmployeeWithProjectDto employeeWithProjectDto);

    void removeEmployeeToProject(Long projectId, Long employeeId);

    List<ProfileEmployeeDto> listEmployeeInProject(Long projectId);

}
