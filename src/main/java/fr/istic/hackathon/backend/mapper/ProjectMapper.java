package fr.istic.hackathon.backend.mapper;

import fr.istic.hackathon.backend.model.Project;
import fr.istic.hackathon.backend.model.dto.ProjectDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    ProjectDto toDto(Project project);

    Project toEntity(ProjectDto projectDto);

    @Mapping(target = "id", ignore = true)
    Project toEntityWithoutId(ProjectDto projectDto);
}
