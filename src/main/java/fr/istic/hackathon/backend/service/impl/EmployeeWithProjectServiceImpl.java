package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.exception.EmployeeInProjectNotFoundException;
import fr.istic.hackathon.backend.exception.ProfileEmployeeNotFoundException;
import fr.istic.hackathon.backend.exception.ProjectNotFoundException;
import fr.istic.hackathon.backend.mapper.EmployeeWithProjectMapper;
import fr.istic.hackathon.backend.model.EmployeeProjectId;
import fr.istic.hackathon.backend.model.Project;
import fr.istic.hackathon.backend.model.dto.EmployeeProjectIdDto;
import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.repository.EmployeeWithProjectRepository;
import fr.istic.hackathon.backend.repository.ProfileEmployeeRepository;
import fr.istic.hackathon.backend.repository.ProjectRepository;
import fr.istic.hackathon.backend.service.EmployeeWithProjectService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class EmployeeWithProjectServiceImpl implements EmployeeWithProjectService {

    private final EmployeeWithProjectRepository employeeWithProjectRepository;
    private final ProfileEmployeeRepository profileEmployeeRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeWithProjectMapper employeeWithProjectMapper;

    @Override
    public EmployeeWithProjectDto addEmployeeToProject(Long projectId, Long employeeId, Optional<LocalDateTime> startOpt, Optional<LocalDateTime> endOpt) {
        profileEmployeeRepository
                .findById(employeeId)
                .orElseThrow(() -> new ProfileEmployeeNotFoundException("Employee not found with id " + employeeId));

        Project project = projectRepository
                .findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id " + projectId));

        EmployeeProjectId id = new EmployeeProjectId(employeeId, projectId);
        if (employeeWithProjectRepository.existsById(id)) {
            throw new HttpServerErrorException(
                    HttpStatus.CONFLICT,
                    "Employee already assigned to project with id " + id
            );
        }

        LocalDateTime start = startOpt.orElse(project.getStartDate());
        LocalDateTime end = endOpt.orElse(project.getEndDate());

        EmployeeWithProjectDto employeeWithProjectDto = new EmployeeWithProjectDto(
                new EmployeeProjectIdDto(employeeId, projectId),
                start,
                end
        );

        employeeWithProjectRepository.save(employeeWithProjectMapper.toEntity(employeeWithProjectDto));

        return employeeWithProjectDto;
    }

    @Override
    public void addEmployeeToProject(EmployeeWithProjectDto employeeWithProjectDto) {

        EmployeeProjectIdDto id = employeeWithProjectDto.id();
        profileEmployeeRepository.findById(id.profileEmployeeId())
                .orElseThrow(() -> new ProfileEmployeeNotFoundException("Employee not found with id " + id.profileEmployeeId()));
        projectRepository.findById(id.projectId())
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id " + id.projectId()));
        employeeWithProjectRepository.save(employeeWithProjectMapper.toEntity(employeeWithProjectDto));
    }

    @Override
    public void removeEmployeeToProject(Long projectId, Long employeeId) {
        profileEmployeeRepository
                .findById(employeeId)
                .orElseThrow(() -> new ProfileEmployeeNotFoundException("Employee not found with id " + employeeId));

        projectRepository
                .findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id " + projectId));

        if(employeeWithProjectRepository.deleteByEmployee(projectId, employeeId).isEmpty()) {
            throw new EmployeeInProjectNotFoundException(projectId, employeeId);
        }
    }

    @Override
    public List<ProfileEmployeeDto> listEmployeeInProject(Long projectId) {
        projectRepository
                .findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id " + projectId));
        return employeeWithProjectRepository.getProfileEmployeeByProjectId(projectId);
    }


}
