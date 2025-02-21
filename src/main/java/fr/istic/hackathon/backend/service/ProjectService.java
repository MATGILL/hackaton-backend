package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.dto.ProjectDto;

public interface ProjectService {

    ProjectDto createProject(ProjectDto projectDto);

    ProjectDto getProjectById(Long id);
}
