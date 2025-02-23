package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.SkillDto;
import fr.istic.hackathon.backend.service.SkillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/v1/skills")
@Tag(name = "Skill")
@AllArgsConstructor
@CrossOrigin(origins = " http://back-svc.indianajobs.svc.cluster.local")
public class SkillController {

    private final Logger logger = Logger.getLogger(SkillController.class.getName());
    private final SkillService skillService;

    @Operation(summary = "List skill")
    @RequestMapping(
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ApiResponse(responseCode = "200", description = "Operation succeed.")
    @PreAuthorize("hasRole('HR') or hasRole('CTO')")
    public List<SkillDto> getSkills() {
        return skillService.getSkillDto();
    }

}
