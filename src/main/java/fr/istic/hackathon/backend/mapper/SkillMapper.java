package fr.istic.hackathon.backend.mapper;

import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.dto.SkillDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface SkillMapper {
    SkillDto toDto(Skill skill);

    Skill toEntity(SkillDto skillDto);
}
