package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;
import fr.istic.hackathon.backend.service.EmployeeWithProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/employee-with-project")
@Tag(name = "Project employees")
public class EmployeeWithProjectController {

    private final EmployeeWithProjectService employeeWithProjectService;

    @Operation(summary = "Assign a employee to a project")
    @PostMapping
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<EmployeeWithProjectDto> createEmployeeWithProject(@RequestBody EmployeeWithProjectDto employeeWithProjectDto) {
        employeeWithProjectService.addEmployeeToProject(employeeWithProjectDto);
        return new ResponseEntity<>(employeeWithProjectDto, HttpStatus.CREATED);
    }
}
