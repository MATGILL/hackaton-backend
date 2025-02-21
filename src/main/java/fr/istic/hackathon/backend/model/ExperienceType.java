package fr.istic.hackathon.backend.model;

import lombok.Getter;

@Getter
public enum ExperienceType {
    THREE_YEARS(3),
    FIVE_YEARS(5),
    TEN_YEARS(10),
    ALL(null); // null signifie aucun filtrage

    // Méthode pour récupérer les années d'expérience associées à l'ExperienceType
    private final Integer years;

    // Constructeur de l'énumération pour attribuer des années d'expérience
    ExperienceType(Integer years) {
        this.years = years;
    }

}
