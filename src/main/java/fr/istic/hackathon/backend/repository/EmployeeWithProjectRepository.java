package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.EmployeeProjectId;
import fr.istic.hackathon.backend.model.EmployeeWithProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeWithProjectRepository extends JpaRepository<EmployeeWithProject, EmployeeProjectId> {

}