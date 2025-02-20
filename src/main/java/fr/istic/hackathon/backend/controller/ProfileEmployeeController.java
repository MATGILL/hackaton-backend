package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.service.CvService;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class ProfileEmployeeController {

    private final ProfileEmployeeService profileEmployeeService;
    private final CvService cvService;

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
    @GetMapping(value = "/profile-employees", produces = MediaType.APPLICATION_JSON_VALUE)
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


    @PutMapping(
            value = "/profile-employee/{id}/cv",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public void uploadCV(@PathVariable Long id,  @RequestParam("file") MultipartFile file) {
        if(file.getSize() > 10000000){
            throw new HttpServerErrorException(HttpStatus.PAYLOAD_TOO_LARGE);
        }

        InputStream stream = null;
        try {
            stream = file.getInputStream();
        } catch (IOException e) {
            throw new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        String mediaType = file.getContentType() == null ? "application/pdf" : file.getContentType();
        cvService.uploadCV(id.toString(), stream, mediaType);
    }


    @GetMapping(
            value = "/profile-employee/{id}/cv",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    public ResponseEntity<InputStreamResource> downloadCV(@PathVariable Long id) {
        InputStreamResource stream = new InputStreamResource(cvService.downloadCV(id.toString()));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .body(stream);
    }
}
