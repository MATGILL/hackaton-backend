package fr.istic.hackathon.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ProfileEmployeeNotFoundException extends RuntimeException {

    public ProfileEmployeeNotFoundException(String message) {
        super(message);
    }
}