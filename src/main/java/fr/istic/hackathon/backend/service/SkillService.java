package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.dto.SkillDto;

import java.util.List;
import java.util.Optional;

public interface SkillService {

    List<SkillDto> getSkillDto();

    Optional<Skill> getSkill(Long id);

    void addSkill(Skill skill);

    void deleteSkill(Skill skill);

}
