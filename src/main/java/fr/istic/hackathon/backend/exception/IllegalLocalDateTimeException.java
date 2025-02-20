package fr.istic.hackathon.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class IllegalLocalDateTimeException extends RuntimeException {
    public IllegalLocalDateTimeException(String message) {
        super(message);
    }
}
