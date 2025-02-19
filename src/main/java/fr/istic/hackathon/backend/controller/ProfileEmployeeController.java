package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import org.springframework.http.HttpStatus;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class ProfileEmployeeController {

    private final ProfileEmployeeService profileEmployeeService;

    @GetMapping(value = "/profile-employee/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HR') or hasRole('CTO')")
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
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<EmployeePageDto> findAllEmployees(
            @RequestParam int pageNo,
            @RequestParam int itemPerPage,
            @RequestParam String fullName,
            @RequestParam String orderBy) {

        EmployeePageDto result = profileEmployeeService
                .findAllEmployees(pageNo, itemPerPage, fullName, orderBy);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
