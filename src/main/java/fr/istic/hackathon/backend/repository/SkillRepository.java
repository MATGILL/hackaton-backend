package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    @Query("""
            select s from Skill s
            where s.keyword in :keywords
            """)
    List<Skill> findSkillsByKeywords(@Param("keywords") List<String> keywords);

    @Query(value = "SELECT s.keyword FROM skill s " +
            "JOIN employee_with_skill ews ON s.id_skill = ews.fk_id_skill " +
            "WHERE ews.fk_id_profile_employee = :employeeId", nativeQuery = true)
    List<String> findSkillByEmployeeId(@Param("employeeId") Long employeeId);

}