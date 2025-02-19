package fr.istic.hackathon.backend.model.dto;

import java.io.Serializable;

/**
 * DTO for {@link fr.istic.hackathon.backend.model.Site}
 */
public record SiteDto(String name) implements Serializable {
}