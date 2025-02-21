package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.EmployeeProjectId;
import fr.istic.hackathon.backend.model.EmployeeWithProject;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeWithProjectRepository extends JpaRepository<EmployeeWithProject, EmployeeProjectId> {


    @Modifying
    @Query("""
            DELETE FROM EmployeeWithProject p
            WHERE p.id.projectId = :projectId AND p.id.profileEmployeeId = :employeeId
            """)
    Optional<EmployeeProjectId> deleteByEmployee(@Param("projectId") Long projectId, @Param("employeeId") Long employeeId);

    @Modifying
    @Query("""
            SELECT p
            FROM EmployeeWithProject e RIGHT JOIN FETCH ProfileEmployee p
            WHERE e.id.projectId = :projectId
            """)
    List<ProfileEmployeeDto> getProfileEmployeeByProjectId(@Param("projectId") Long projectId);
}