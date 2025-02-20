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
}