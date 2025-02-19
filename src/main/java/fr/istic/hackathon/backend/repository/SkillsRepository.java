package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SkillsRepository extends JpaRepository<Skill, Long> {

    List<Skill> getSkillByIdIn(Collection<Long> ids);

    List<Skill> getSkillByKeywordIn(Collection<String> keywords);

}