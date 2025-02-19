package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/profile-employee/")
public class ProfileEmployeeController {

    private final ProfileEmployeeService profileEmployeeService;

    @GetMapping(value = "{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProfileEmployeeDto> getProfileEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(profileEmployeeService.getProfileEmployeeById(id));
    }
}
