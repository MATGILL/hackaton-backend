package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.repository.dto.DTOProfileEmployeeRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileEmployeeRepository extends JpaRepository<ProfileEmployee, Long>, DTOProfileEmployeeRepository {
}