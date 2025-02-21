package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.exception.ProfileEmployeeNotFoundException;
import fr.istic.hackathon.backend.exception.ProjectNotFoundException;
import fr.istic.hackathon.backend.mapper.EmployeeWithProjectMapper;
import fr.istic.hackathon.backend.model.dto.EmployeeProjectIdDto;
import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;
import fr.istic.hackathon.backend.repository.EmployeeWithProjectRepository;
import fr.istic.hackathon.backend.repository.ProfileEmployeeRepository;
import fr.istic.hackathon.backend.repository.ProjectRepository;
import fr.istic.hackathon.backend.service.EmployeeWithProjectService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class EmployeeWithProjectServiceImpl implements EmployeeWithProjectService {

    private final EmployeeWithProjectRepository employeeWithProjectRepository;
    private final ProfileEmployeeRepository profileEmployeeRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeWithProjectMapper employeeWithProjectMapper;

    @Override
    public void addEmployeeToProject(EmployeeWithProjectDto employeeWithProjectDto) {
        EmployeeProjectIdDto id = employeeWithProjectDto.id();
        profileEmployeeRepository.findById(id.profileEmployeeId())
                .orElseThrow(() -> new ProfileEmployeeNotFoundException("Employee not found with id " + id.profileEmployeeId()));
        projectRepository.findById(id.projectId())
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id " + id.projectId()));
        employeeWithProjectRepository.save(employeeWithProjectMapper.toEntity(employeeWithProjectDto));
    }
}
