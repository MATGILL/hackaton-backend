package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.ExperienceType;
import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.model.dto.ProjectDto;

import java.time.LocalDateTime;
import java.util.List;

public interface ProfileEmployeeService {

    /**
     * Récupère le profil d'un employé par son identifiant.
     *
     * @param id l'identifiant de l'employé
     * @return {@link ProfileEmployeeDto} le profil de l'employé correspondant
     */
    ProfileEmployeeDto getProfileEmployeeById(Long id);

    ProfileEmployeeDto createProfileEmployee(ProfileEmployeeDto profileEmployeeDto);

    EmployeePageDto findAllEmployees(int pageNo, int itemPerPage, String fullName, String orderBy);

    EmployeePageDto findFilteredProfiles(List<Long> skills, ExperienceType experience,
                                         LocalDateTime startDate, LocalDateTime endDate,
                                         int pageNo, int itemPerPage);

    ProfileEmployeeDto putProfileEmployee(Long id, ProfileEmployeeDto profileEmployeeDto);

    List<EmployeeWithProjectDto> getProjectByEmployeeId(Long id);
}
