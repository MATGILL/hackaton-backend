package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;

public interface ProfileEmployeeService {
    void createProfileEmployee(ProfileEmployeeDto profileEmployeeDto);

    EmployeePageDto findAllEmployees(int pageNo, int itemPerPage, String fullName, String orderBy);
}
