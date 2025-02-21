package fr.istic.hackathon.backend.mapper;

import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.model.Site;
import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ProfileEmployeeMapper {

    @Mapping(target = "siteName", source = "site.name")
    @Mapping(target = "skillKeywords", expression = "java(keywords)")
    ProfileEmployeeDto toDto(ProfileEmployee profileEmployee, @Context List<String> keywords);

    @Mapping(target = "siteName", source = "site.name")
    @Mapping(target = "skillKeywords", source = "skills", qualifiedByName = "mapSkills")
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
    default List<String> mapSkills(List<Skill> keywords) {
        return keywords != null ? keywords.stream().map(Skill::getKeyword).collect(Collectors.toList()) : List.of();
    }

}
