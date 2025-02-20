package fr.istic.hackathon.backend.repository.custom;

import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomProfileEmployeeRepository {
    Optional<ProfileEmployeeDto> getDtoById(Long id);

    Page<ProfileEmployeeDto> findEmployeePageDtoByFullName(String fullName, Pageable pageable);

    Page<ProfileEmployeeDto> findEmployeePageDtoByFirstnameAndLastname(
            String firstname,
            String lastname,
            Pageable pageable);
}
