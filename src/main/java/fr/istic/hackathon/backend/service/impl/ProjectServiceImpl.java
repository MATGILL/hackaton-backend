package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.exception.IllegalLocalDateTimeException;
import fr.istic.hackathon.backend.exception.ProjectNotFoundException;
import fr.istic.hackathon.backend.mapper.ProjectMapper;
import fr.istic.hackathon.backend.model.Project;
import fr.istic.hackathon.backend.model.dto.ProjectDto;
import fr.istic.hackathon.backend.repository.ProjectRepository;
import fr.istic.hackathon.backend.service.ProjectService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    @Override
    public ProjectDto createProject(ProjectDto projectDto) {
        if (projectDto == null) {
            throw new IllegalArgumentException("Project DTO cannot be null");
        }

        LocalDateTime startDate = projectDto.startDate();
        LocalDateTime endDate = projectDto.endDate();

        if (startDate.isAfter(endDate)) {
            throw new IllegalLocalDateTimeException("Start date must be before end date");
        }


        Project projectEntity = projectMapper.toEntityWithoutId(projectDto);
        Project savedProject = projectRepository.save(projectEntity);
        ProjectDto savedProjectDto = projectMapper.toDto(savedProject);

        logger.info("Project created successfully with id {}", savedProject.getId());
        return savedProjectDto;
    }

    @Override
    public ProjectDto getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id " + id));
        return projectMapper.toDto(project);
    }

    @Override
    public List<ProjectDto> listProject() {
        return projectRepository.findAll().stream().map(projectMapper::toDto).collect(Collectors.toList());
    }
}
