package fr.istic.hackathon.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class EmployeeInProjectNotFoundException extends RuntimeException {
    public EmployeeInProjectNotFoundException(Long projectId, Long employeeId) {
        super("Employee with id " + employeeId + " not found in project " + projectId);
    }
}