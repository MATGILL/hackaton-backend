package fr.istic.hackathon.backend.mapper;

import fr.istic.hackathon.backend.model.ProfileEmployee;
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

    default List<String> mapSkills(List<String> skills) {
        return skills != null ? skills : new ArrayList<>();
    }
}