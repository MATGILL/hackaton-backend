package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.exception.PaginationException;
import fr.istic.hackathon.backend.model.ExperienceType;
import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class ProfileEmployeeController {

    private final ProfileEmployeeService profileEmployeeService;

    @GetMapping(value = "/profile-employee/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProfileEmployeeDto> getProfileEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(profileEmployeeService.getProfileEmployeeById(id));
    }

    /**
     * Crée un nouvel employé.
     *
     * @param profileEmployeeDto le DTO de l'employé à créer
     * @return le DTO de l'employé créé
     */
    @PostMapping(value = "/profile-employee", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<ProfileEmployeeDto> createEmployee(
            @RequestBody ProfileEmployeeDto profileEmployeeDto) {
        profileEmployeeService.createProfileEmployee(profileEmployeeDto);
        return new ResponseEntity<>(profileEmployeeDto, HttpStatus.CREATED);
    }

    /**
     * Renvoie un record composé de la liste des employés filtrés par le nom complet (fusion de lastName et firstName)
     * et du nombre maximal de pages.
     *
     * @param pageNo      numéro de la page à récupérer
     * @param itemPerPage nombre d'éléments par page
     * @param fullName    nom complet (fusion de lastName et firstName) pour le filtrage
     * @param orderBy     ordre de tri (ascendant ou descendant)
     * @return un EmployeePageDTO contenant la liste des employés et la page max
     */
    @GetMapping(value = "/profile-employees", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmployeePageDto> findAllEmployees(
            @RequestParam int pageNo,
            @RequestParam int itemPerPage,
            @RequestParam String fullName,
            @RequestParam String orderBy) {

        EmployeePageDto result = profileEmployeeService
                .findAllEmployees(pageNo, itemPerPage, fullName, orderBy);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    /**
     * Renvoie un record composé de la liste des employés filtrés fonction des compétences,
     * de l'expérience, de la période (date de début et de fin), avec une pagination
     * des résultats.
     *
     * @param pageNo       Le numéro de la page à retourner. (Pagination)
     * @param itermPerPage Le nombre d'éléments par page. (Pagination)
     * @param skillsId     Liste d'IDs des compétences à filtrer.
     * @param experience   Nombre d'années d'expérience minimale.
     * @param start_date   Date de début pour la période à filtrer.
     * @param end_date     Date de fin pour la période à filtrer.
     * @return un EmployeePageDTO contenant la liste des employés filtré et la page max
     * @throws PaginationException Si les paramètres de pagination sont invalides (par exemple,
     *                             une page ou un nombre d'éléments par page négatif).
     */
    @GetMapping(value = "/profile-employees/filter", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmployeePageDto> filterAllEmployees(
            @RequestParam int pageNo,
            @RequestParam int itermPerPage,
            @RequestParam(required = false) List<Long> skillsId,//TODO utiliser une liste de SkillDto
            @RequestParam(required = false) ExperienceType experience,
            @RequestParam(required = false) LocalDateTime start_date,
            @RequestParam(required = false) LocalDateTime end_date
    ) {
        EmployeePageDto result = profileEmployeeService.findFilteredProfiles(skillsId, experience, start_date, end_date, pageNo, itermPerPage);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
