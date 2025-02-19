package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import org.springframework.stereotype.Service;
import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;

@Service
public interface ProfileEmployeeService {

    /**
     * Récupère le profil d'un employé par son identifiant.
     *
     * @param id l'identifiant de l'employé
     * @return {@link ProfileEmployeeDto} le profil de l'employé correspondant
     */
    ProfileEmployeeDto getProfileEmployeeById(Long id);

    void createProfileEmployee(ProfileEmployeeDto profileEmployeeDto);

    EmployeePageDto findAllEmployees(int pageNo, int itemPerPage, String fullName, String orderBy);
}
