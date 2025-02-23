package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.SiteDto;
import fr.istic.hackathon.backend.service.SiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@AllArgsConstructor
@RequestMapping("/api/v1/sites")
@Tag(name = "Site")
@RestController
public class SiteController {

    private final SiteService siteService;

    @Operation(summary = "List site")
    @RequestMapping(
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ApiResponse(responseCode = "200", description = "Operation succeed.")
    public List<SiteDto> getSites() {
        return siteService.getSites();
    }
}
