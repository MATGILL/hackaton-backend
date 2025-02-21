package fr.istic.hackathon.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ProfileEmployeeAlreadyInProject extends RuntimeException {
    public ProfileEmployeeAlreadyInProject(Long projectId, Long employeeId) {
        super("Employee with id " + employeeId + " already exists in project " + projectId);
    }
}
