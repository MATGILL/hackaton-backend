package fr.istic.hackathon.backend.model.dto;


public record UserInfoDto(
        String id,
        String name,
        String email,
        String role
) {
}
