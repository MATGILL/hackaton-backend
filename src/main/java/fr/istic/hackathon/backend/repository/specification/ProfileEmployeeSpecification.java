package fr.istic.hackathon.backend.repository.specification;

import fr.istic.hackathon.backend.model.ExperienceType;
import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.model.Skill;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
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
     * compétences de l'employé correspondent à toutes celles fournies dans la liste des IDs de compétences.
     *
     * @param skillIds Liste des identifiants des compétences à filtrer.
     * @return La spécification pour filtrer les employés en fonction des compétences.
     */
    public static Specification<ProfileEmployee> hasAllSkills(List<Long> skillIds) {
        return (root, query, criteriaBuilder) -> {
            if (skillIds == null || skillIds.isEmpty()) {
                return criteriaBuilder.conjunction(); // Pas de filtre si la liste est vide
            }

            // Sous-requête pour compter le nombre de compétences correspondantes
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<ProfileEmployee> subRoot = subquery.from(ProfileEmployee.class);
            Join<ProfileEmployee, Skill> subSkills = subRoot.join("skills");

            subquery.select(subRoot.get("id"))
                    .where(
                            subRoot.get("id").in(root.get("id")),
                            subSkills.get("id").in(skillIds)
                    )
                    .groupBy(subRoot.get("id"))
                    .having(criteriaBuilder.equal(criteriaBuilder.countDistinct(subSkills.get("id")), skillIds.size()));

            return criteriaBuilder.exists(subquery);
        };
    }


    /**
     * Filtre les employés en fonction du nombre d'années d'expérience.
     * Ce filtre sélectionne les employés ayant une expérience supérieure ou égale
     * au nombre d'années spécifié dans le paramètre {@link ExperienceType}.
     *
     * @param experience Type d'expérience à filtrer représenté par un enum {@link ExperienceType}.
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
     * spécifié, ou qui n'ont aucun projet durant cette période.
     *
     * @param startDate Date de début de l'intervalle de disponibilité.
     * @param endDate   Date de fin de l'intervalle de disponibilité.
     * @return La spécification pour filtrer les employés en fonction de leur disponibilité.
     */
    public static Specification<ProfileEmployee> hasAvailability(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, criteriaBuilder) -> {
            // Si startDate et endDate sont non nuls
            if (startDate != null && endDate != null) {
                // Jointure avec la table des projets (LEFT JOIN pour inclure les employés sans projet)
                var employeeWithProjectJoin = root.join("projects", JoinType.LEFT);

                // Condition pour vérifier que l'employé a soit aucun projet soit tous ses projets ne chevauchent pas la plage
                query.orderBy(criteriaBuilder.asc(root.get("firstName")));// Ordonner par la date de début du projet

                return criteriaBuilder.or(
                        // Cas où l'employé n'a pas de projet (projet == null)
                        criteriaBuilder.isNull(employeeWithProjectJoin.get("id")),
                        // Cas où l'employé a des projets mais aucun projet ne chevauche la plage de dates
                        criteriaBuilder.and(
                                criteriaBuilder.lessThan(employeeWithProjectJoin.get("endDate"), startDate), // Le projet se termine avant la plage
                                criteriaBuilder.greaterThan(employeeWithProjectJoin.get("startDate"), endDate)  // Le projet commence après la plage
                        )
                );
            }
            return criteriaBuilder.conjunction(); // Pas de filtre si startDate ou endDate est null
        };
    }


}
