package fr.istic.hackathon.backend.mapper;

import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.model.Site;
import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ProfileEmployeeMapper {

    @Mapping(target = "skillKeywords", source = "skills", qualifiedByName = "mapSkills")
    @Mapping(target = "siteName", source = "site.name")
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
    default List<String> mapSkills(List<Skill> skills) {
        return skills != null ? skills.stream().map(Skill::getKeyword).collect(Collectors.toList()) : List.of();
    }
}
