package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.model.dto.ProjectDto;
import fr.istic.hackathon.backend.service.EmployeeWithProjectService;
import fr.istic.hackathon.backend.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Nonnull;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@AllArgsConstructor
@Tag(name = "Project")
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final EmployeeWithProjectService employeeWithProjectService;


    @Operation(summary = "Create project")
    @PostMapping(value = "/",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<ProjectDto> createProject(@RequestBody ProjectDto projectDto) {
        return new ResponseEntity<>(projectService.createProject(projectDto), HttpStatus.CREATED);
    }

    @Operation(summary = "List projects")
    @RequestMapping(
            value = "/",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<List<ProjectDto>> listProjects() {
        return new ResponseEntity<>(projectService.listProject(), HttpStatus.CREATED);
    }

    @Operation(summary = "List employee in project")
    @RequestMapping(
            method = RequestMethod.GET,
            value = "/{projectId}/profile-employees/"
    )
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<List<ProfileEmployeeDto>> listEmployeeInProject(
            @PathVariable @Nonnull Long projectId
    ) {
        return new ResponseEntity<>(
                employeeWithProjectService.listEmployeeInProject(projectId),
                HttpStatus.OK
        );
    }


    @Operation(summary = "Get project by id")
    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<ProjectDto> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @Operation(summary = "Assign a employee to a project")
    @PostMapping("/{projectId}/profile-employees/{employeeId}/")
    @PreAuthorize("hasRole('CTO')")
    @ApiResponse(responseCode = "409", description = "Employee already assign to this project.")
    public ResponseEntity<EmployeeWithProjectDto> createEmployeeWithProject(
            @PathVariable @Nonnull Long projectId,
            @PathVariable @Nonnull Long employeeId,
            @RequestParam(required = false, value = "Optional by default project start date") LocalDateTime start,
            @RequestParam(required = false, value = "Optional by default project end date") LocalDateTime end
    ) {

        EmployeeWithProjectDto dto = employeeWithProjectService.addEmployeeToProject(
                projectId,
                employeeId,
                Optional.ofNullable(start),
                Optional.ofNullable(end)
        );

        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    @Operation(summary = "Unassign a employee from a project")
    @RequestMapping(
            method = RequestMethod.DELETE,
            value = "/{projectId}/profile-employees/{employeeId}/"
    )
    @ApiResponse(responseCode = "404", description = "Employee not assigned to this project.")
    @PreAuthorize("hasRole('CTO')")
    public void removeEmployeeWithProject(
            @PathVariable @Nonnull Long projectId,
            @PathVariable @Nonnull Long employeeId
    ) {
        employeeWithProjectService.removeEmployeeToProject(projectId, employeeId);
    }


}
