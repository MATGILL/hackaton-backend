package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.exception.PaginationException;
import fr.istic.hackathon.backend.model.ExperienceType;
import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.model.dto.ProjectDto;
import fr.istic.hackathon.backend.service.CvService;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.core.io.InputStreamResource;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@RestController
@AllArgsConstructor
@Tag(name = "Employee profile")
@RequestMapping("/api/v1")
public class ProfileEmployeeController {

    private final ProfileEmployeeService profileEmployeeService;
    private final CvService cvService;

    @Operation(summary = "Get employee profile by id")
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
    @Operation(summary = "Create employee profile")
    @PostMapping(value = "/profile-employee", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<ProfileEmployeeDto> createEmployee(
            @RequestBody ProfileEmployeeDto profileEmployeeDto) {
        return new ResponseEntity<>(profileEmployeeService.createProfileEmployee(profileEmployeeDto), HttpStatus.CREATED);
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
    @Operation(summary = "List employee profile")
    @GetMapping(value = "/profile-employees", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HR') or hasRole('CTO')")
    public ResponseEntity<EmployeePageDto> findAllEmployees(
            @RequestParam int pageNo,
            @RequestParam int itemPerPage,
            @RequestParam String fullName,
            @RequestParam String orderBy
    ) {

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
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<EmployeePageDto> filterAllEmployees(
            @RequestParam int pageNo,
            @RequestParam int itermPerPage,
            @RequestParam(required = false) List<Long> skillsId,
            @RequestParam(required = false) ExperienceType experience,
            @RequestParam(required = false) LocalDateTime start_date,
            @RequestParam(required = false) LocalDateTime end_date
    ) {
        EmployeePageDto result = profileEmployeeService.findFilteredProfiles(skillsId, experience, start_date, end_date, pageNo, itermPerPage);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }


    @Operation(summary = "Upload CV")
    @RequestMapping(
            method = RequestMethod.PUT,
            value = "/profile-employee/{id}/cv",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ApiResponse(responseCode = "200", description = "Upload succeed.", content = { @Content(mediaType = "application/json")})
    @ApiResponse(responseCode = "413", description = "File size must be < 10 MB.")
    @PreAuthorize("hasRole('HR')")
    public void uploadCV(@PathVariable Long id,  @RequestParam("file") MultipartFile file) {
        if(file.getSize() > 10000000){
            throw new HttpServerErrorException(HttpStatus.PAYLOAD_TOO_LARGE);
        }

        InputStream stream;
        try {
            stream = file.getInputStream();
        } catch (IOException e) {
            throw new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        String mediaType = file.getContentType() == null ? "application/pdf" : file.getContentType();
        cvService.uploadCV(id.toString(), stream, mediaType);
    }

    @Operation(summary = "Download CV")
    @RequestMapping(
            method = RequestMethod.GET,
            value = "/profile-employee/{id}/cv",
            name = "Download CV"
    )
    @ApiResponse(responseCode = "200", description = "Download succeed.", content = { @Content(mediaType = MediaType.APPLICATION_PDF_VALUE)})
    @ApiResponse(responseCode = "404", description = "CV not found.")
    @PreAuthorize("hasRole('HR') or hasRole('CTO')")
    public ResponseEntity<InputStreamResource> downloadCV(@PathVariable Long id) {
        InputStreamResource stream = new InputStreamResource(cvService.downloadCV(id.toString()));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .body(stream);
    }


    @Operation(summary = "List employee projects")
    @RequestMapping(
            method = RequestMethod.GET,
            value = "/profile-employee/{id}/projects",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ApiResponse(responseCode = "200", description = "Operation succeed.")
    @PreAuthorize("hasRole('HR') or hasRole('CTO')")
    public ResponseEntity<List<ProjectDto>> listEmployeeProject(@PathVariable Long id) {
        List<ProjectDto> result = profileEmployeeService.getProjectByEmployeeId(id);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @Operation(summary = "Remove an existing ProfileEmployee")
    @DeleteMapping(value = "/profile-employees/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", description = "Operation succeed.")
    @ApiResponse(responseCode = "404", description = "ProfileEmployee Not Found.")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<String> deleteProfileEmployee(@PathVariable Long id){
        profileEmployeeService.deleteProfileEmployee(id);
        return new ResponseEntity<>("Profile employée supprimé avec succès.", HttpStatus.OK);
    }
}
