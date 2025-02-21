package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;

public interface EmployeeWithProjectService {

    void addEmployeeToProject(EmployeeWithProjectDto employeeWithProjectDto);
}
