package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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
}
