package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.service.impl.ProfileEmployeeServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class ProfileEmployeeController {

    private ProfileEmployeeServiceImpl profileEmployeeService;

    @PostMapping("/profile-employee")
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
    @GetMapping("/profile-employees/{pageNo}/{itemPerPage}/{fullName}/{orderBy}")
    public ResponseEntity<EmployeePageDto> findAllEmployees(
            @PathVariable int pageNo,
            @PathVariable int itemPerPage,
            @PathVariable String fullName,
            @PathVariable String orderBy) {

        EmployeePageDto result = profileEmployeeService
                .findAllEmployees(pageNo, itemPerPage, fullName, orderBy);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
