package fr.istic.hackathon.backend.repository.custom;

import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomProfileEmployeeRepository {
    Optional<ProfileEmployeeDto> getDtoById(Long id);
}
