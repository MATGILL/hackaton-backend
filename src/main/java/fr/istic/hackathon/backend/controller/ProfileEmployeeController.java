package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.repository.ProfileEmployeeRepository;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile-employee")
@AllArgsConstructor
public class ProfileEmployeeController {

    private ProfileEmployeeRepository profileEmployeeRepository;

}
