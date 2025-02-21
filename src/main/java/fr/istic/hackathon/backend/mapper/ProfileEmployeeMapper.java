package fr.istic.hackathon.backend.mapper;

import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.model.Site;
import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.ArrayList;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ProfileEmployeeMapper {

    @Mapping(target = "siteName", source = "site.name")
    @Mapping(target = "skillKeywords", expression = "java(mapSkills(skills))")
    ProfileEmployeeDto toDto(ProfileEmployee profileEmployee, @Context List<String> skills);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "firstName", source = "profileEmployeeDto.firstName")
    @Mapping(target = "lastName", source = "profileEmployeeDto.lastName")
    @Mapping(target = "mail", source = "profileEmployeeDto.mail")
    @Mapping(target = "experienceYears", source = "profileEmployeeDto.experienceYears")
    @Mapping(target = "site", source = "site")
    @Mapping(target = "skills", source = "skills")
    ProfileEmployee toEntity(ProfileEmployeeDto profileEmployeeDto, Site site, List<Skill> skills);

    @Named("mapSkills")
    default List<String> mapSkills(List<Skill> skills) {
        return skills != null ? skills.stream().map(Skill::getKeyword).collect(Collectors.toList()) : List.of();
    }
}