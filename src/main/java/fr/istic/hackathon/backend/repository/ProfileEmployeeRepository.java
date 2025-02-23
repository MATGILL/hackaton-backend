package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.EmployeeWithProject;
import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.model.Project;
import fr.istic.hackathon.backend.model.dto.ProjectDto;
import fr.istic.hackathon.backend.repository.custom.CustomProfileEmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProfileEmployeeRepository extends JpaRepository<ProfileEmployee, Long>, CustomProfileEmployeeRepository, JpaSpecificationExecutor<ProfileEmployee> {

    // This method uses a constructor expression to map ProfileEmployee fields into ProfileEmployeeDto.
    // Note: The skillKeywords field is set to null because JPQL does not easily support mapping a collection
    // into a DTO constructor. You may need a native query or a separate query for that.
    @Query("""
            SELECT p
            FROM ProfileEmployee p
            WHERE CONCAT(LOWER(p.firstName), ' ', LOWER(p.lastName)) LIKE LOWER(CONCAT('%', :fullName, '%'))
            """)
    Page<ProfileEmployee> findEmployeePageDtoByFullName(@Param("fullName") String fullName, Pageable pageable);


    // This method searches using two parameters (firstName and lastName) and returns the DTO.
    @Query("""
            SELECT p
            FROM ProfileEmployee p
            WHERE LOWER(p.firstName) LIKE LOWER(CONCAT('%', :firstname, '%'))
            AND LOWER(p.lastName) LIKE LOWER(CONCAT('%', :lastname, '%'))
            """)
    Page<ProfileEmployee> findEmployeePageDtoByFirstnameAndLastname(
            @Param("firstname") String firstname,
            @Param("lastname") String lastname,
            Pageable pageable);


    @Query("""
            SELECT p
            FROM EmployeeWithProject e RIGHT JOIN FETCH Project p ON e.id.projectId = p.id
            WHERE e.id.profileEmployeeId = :employeeId
            """)
    List<Project> getProjectByProfileEmployeeId(@Param("employeeId") Long employeeId);


    @Query("""
            SELECT e
            FROM EmployeeWithProject e
            WHERE e.id.profileEmployeeId = :employeeId
            """)
    List<EmployeeWithProject> getEmployeeAssignByProjectId(@Param("employeeId") Long employeeId);
}