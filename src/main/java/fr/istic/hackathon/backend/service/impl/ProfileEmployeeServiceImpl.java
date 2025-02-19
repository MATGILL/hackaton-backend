package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.exceptions.ProfileEmployeeNotFoundException;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.repository.ProfileEmployeeRepository;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProfileEmployeeServiceImpl implements ProfileEmployeeService {

    private final ProfileEmployeeRepository profileEmployeeRepository;


    @Override
    public ProfileEmployeeDto getProfileEmployeeById(Long id) {
        return profileEmployeeRepository.getDtoById(id).orElseThrow(() -> new ProfileEmployeeNotFoundException("No profile employee found with is " + id));

    }
}
