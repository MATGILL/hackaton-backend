package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.ProfileEmployee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileEmployeeRepository extends JpaRepository<ProfileEmployee, Long> {
}