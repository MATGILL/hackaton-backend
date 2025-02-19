package fr.istic.hackathon.backend.exceptions;

public class ProfileEmployeeNotFoundException extends RuntimeException {

    public ProfileEmployeeNotFoundException(String message) {
        super(message);
    }
}