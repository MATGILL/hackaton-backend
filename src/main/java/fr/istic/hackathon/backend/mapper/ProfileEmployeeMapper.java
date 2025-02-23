package fr.istic.hackathon.backend.mapper;

import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.model.Site;
import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.model.dto.SkillDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ProfileEmployeeMapper {

    @Mapping(target = "siteName", source = "site.name")
    @Mapping(target = "skillDtos", expression = "java(skillsDto)")
    ProfileEmployeeDto toDto(ProfileEmployee profileEmployee, @Context List<SkillDto> skillsDto);

    @Mapping(target = "siteName", source = "site.name")
    @Mapping(target = "skillDtos", source = "skills", qualifiedByName = "mapSkills")
    ProfileEmployeeDto toDto(ProfileEmployee profileEmployee);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "firstName", source = "profileEmployeeDto.firstName")
    @Mapping(target = "lastName", source = "profileEmployeeDto.lastName")
    @Mapping(target = "mail", source = "profileEmployeeDto.mail")
    @Mapping(target = "experienceYears", source = "profileEmployeeDto.experienceYears")
    @Mapping(target = "site", source = "site")
    @Mapping(target = "skills", source = "skills")
    ProfileEmployee toEntity(ProfileEmployeeDto profileEmployeeDto, Site site, List<Skill> skills);


    @Named("mapSkills")
    default List<SkillDto> mapSkills(List<Skill> skillsDto) {
        return skillsDto != null ? skillsDto.stream().map(skill -> new SkillDto(skill.getId(), skill.getKeyword())).collect(Collectors.toList()) : List.of();
    }

}
