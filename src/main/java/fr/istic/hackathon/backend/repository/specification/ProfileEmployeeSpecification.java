package fr.istic.hackathon.backend.repository.specification;

import fr.istic.hackathon.backend.model.ExperienceType;
import fr.istic.hackathon.backend.model.ProfileEmployee;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spécifications de filtres pour les employés (ProfileEmployee).
 * Pour plus d'informations sur l'utilisation des spécifications avec Spring Data JPA,
 * consultez cet article :
 * <a href="https://vladmihalcea.com/spring-data-jpa-specification/">The best way to use the Spring Data JPA Specification</a>
 */
public class ProfileEmployeeSpecification {

    /**
     * Filtre les employés par leurs compétences.
     * Ce filtre applique une jointure sur la table des compétences et vérifie si les
     * compétences de l'employé correspondent à celles fournies dans la liste des IDs de compétences.
     *
     * @param skillIds Liste des identifiants des compétences à filtrer.
     * @return La spécification pour filtrer les employés en fonction des compétences.
     */
    public static Specification<ProfileEmployee> hasSkills(List<Long> skillIds) {
        return (root, query, criteriaBuilder) -> {
            if (skillIds != null && !skillIds.isEmpty()) {
                // Applique une jointure sur la table des compétences et filtre par ID de compétence
                return criteriaBuilder.and(root.join("skills").get("id").in(skillIds));
            }
            return criteriaBuilder.conjunction(); // Si aucune compétence n'est spécifiée, on ne filtre pas
        };
    }

    /**
     * Filtre les employés en fonction du nombre d'années d'expérience.
     * Ce filtre sélectionne les employés ayant une expérience supérieure ou égale
     * au nombre d'années spécifié.
     *
     * @param experience Nombre d'années d'expérience à filtrer représenté par un enum {@link ExperienceType}.
     * @return La spécification pour filtrer les employés en fonction de leur expérience.
     */
    public static Specification<ProfileEmployee> hasExperience(ExperienceType experience) {

        // Obtenir l'expérience en années à partir de l'ExperienceType
        Integer experienceYears = (experience != null) ? experience.getYears() : null;

        return (root, query, criteriaBuilder) -> {
            if (experienceYears != null && experienceYears > 0) {
                // Applique un filtre pour l'expérience en années
                return criteriaBuilder.greaterThanOrEqualTo(root.get("experienceYears"), experienceYears);
            }
            return criteriaBuilder.conjunction(); // Si aucune expérience n'est spécifiée ou "ALL", on ne filtre pas
        };
    }

    /**
     * Filtre les employés en fonction de leur disponibilité dans un intervalle de dates.
     * Ce filtre applique une jointure sur la table des projets et sélectionne les employés
     * ayant des projets dont les dates de début ou de fin se chevauchent avec l'intervalle de dates
     * spécifié.
     *
     * @param startDate Date de début de l'intervalle de disponibilité.
     * @param endDate   Date de fin de l'intervalle de disponibilité.
     * @return La spécification pour filtrer les employés en fonction de leur disponibilité.
     */
    public static Specification<ProfileEmployee> hasAvailability(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, criteriaBuilder) -> {
            if (startDate != null && endDate != null) {
                // Effectue une jointure avec la table des projets et vérifie les dates de disponibilité
                var employeeWithProjectJoin = root.join("projects"); // Remplace "projects" par la relation de jointure réelle
                return criteriaBuilder.or(
                        criteriaBuilder.between(employeeWithProjectJoin.get("startDate"), startDate, endDate),
                        criteriaBuilder.between(employeeWithProjectJoin.get("endDate"), startDate, endDate)
                );
            }
            return criteriaBuilder.conjunction(); // Pas de filtre si startDate ou endDate est null
        };
    }
}
