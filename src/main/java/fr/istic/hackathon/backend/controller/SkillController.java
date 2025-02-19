package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.SkillDto;
import fr.istic.hackathon.backend.service.SkillService;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/v1/skills/")
@AllArgsConstructor
public class SkillController {

    private final Logger logger = Logger.getLogger(SkillController.class.getName());
    private final SkillService skillService;

    @RequestMapping(
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('HR') or hasRole('CTO')")
    public List<SkillDto> getSkills() {
        return skillService.getSkillDto();
    }

}
