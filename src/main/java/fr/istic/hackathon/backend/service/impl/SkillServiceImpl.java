package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.dto.SkillDto;
import fr.istic.hackathon.backend.repository.SkillRepository;
import fr.istic.hackathon.backend.service.SkillService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@AllArgsConstructor
public class SkillServiceImpl implements SkillService {

    private SkillRepository skillRepository;

    @Override
    public List<SkillDto> getSkillDto() {
        return skillRepository.findAll().stream().map(Skill::toDto).toList();
    }

    @Override
    public Optional<Skill> getSkill(Long id) {
        return skillRepository.findById(id);
    }

    @Override
    public void addSkill(Skill skill) {
        skillRepository.save(skill);
    }

    @Override
    public void deleteSkill(Skill skill) {
        skillRepository.delete(skill);
    }
}
