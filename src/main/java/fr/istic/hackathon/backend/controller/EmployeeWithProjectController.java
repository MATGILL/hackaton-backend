package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.service.EmployeeWithProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Nonnull;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
@Tag(name = "Project employees")
public class EmployeeWithProjectController {

    private final EmployeeWithProjectService employeeWithProjectService;

    @Operation(summary = "Assign a employee to a project")
    @PostMapping("/employee-with-project")
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<EmployeeWithProjectDto> createEmployeeWithProject(@RequestBody EmployeeWithProjectDto employeeWithProjectDto) {
        employeeWithProjectService.addEmployeeToProject(employeeWithProjectDto);
        return new ResponseEntity<>(employeeWithProjectDto, HttpStatus.CREATED);
    }

    @Operation(summary = "Unassign a employee from a project")
    @RequestMapping(
            method = RequestMethod.DELETE,
            value = "/projects/{projectId}/employee/{employeeId}/"
    )
    @PreAuthorize("hasRole('CTO')")
    public void removeEmployeeWithProject(
            @PathVariable @Nonnull Long projectId,
            @PathVariable @Nonnull Long employeeId
    ) {
        employeeWithProjectService.removeEmployeeToProject(projectId, employeeId);
    }

    @Operation(summary = "List employee in project")
    @RequestMapping(
            method = RequestMethod.GET,
            value = "/projects/{projectId}/employees/"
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

}
