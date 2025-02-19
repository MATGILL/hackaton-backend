package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findSkillByKeyword(String keyword);
}