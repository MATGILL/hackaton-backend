package fr.istic.hackathon.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class SiteDataMismatchException extends RuntimeException {
    public SiteDataMismatchException(String message) {
        super(message);
    }
}