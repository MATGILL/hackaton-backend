package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.dto.ProjectDto;

import java.util.List;

public interface ProjectService {

    ProjectDto createProject(ProjectDto projectDto);

    ProjectDto getProjectById(Long id);

    List<ProjectDto> getProjects();
}
