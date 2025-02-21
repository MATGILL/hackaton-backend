package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.query.CreateTemplateQueryDto;
import fr.istic.hackathon.backend.model.dto.query.TemplateQueryDto;
import fr.istic.hackathon.backend.service.TemplateQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Nonnull;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/v1/templates")
@Tag(name = "Templates Query")
@AllArgsConstructor
public class TemplateQueryController {

    private final Logger logger = Logger.getLogger(TemplateQueryController.class.getName());
    private final TemplateQueryService templateQueryService;

    @Operation(summary = "List query templates owned")
    @RequestMapping(
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('CTO')")
    @ApiResponse(responseCode = "200", description = "Operation succeed.")
    public ResponseEntity<List<TemplateQueryDto>> getTemplates() {
        return ResponseEntity.ok(templateQueryService.getTemplates());
    }

    @Operation(summary = "Create query template")
    @RequestMapping(
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ApiResponse(responseCode = "200", description = "Operation succeed.")
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<TemplateQueryDto> createTemplate(@RequestBody @Nonnull CreateTemplateQueryDto dto) {
        return ResponseEntity.ok(templateQueryService.createTemplate(dto));
    }

    @Operation(summary = "Get template by id")
    @RequestMapping(
            method = RequestMethod.GET,
            path = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ApiResponse(responseCode = "200", description = "Operation succeed.")
    @ApiResponse(responseCode = "401", description = "This template is owned by another CTO.")
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<TemplateQueryDto> getTemplate(@PathVariable @Nonnull Long id) {
        return ResponseEntity.ok(templateQueryService.getTemplateById(id));
    }

    @Operation(summary = "Delete template by id")
    @RequestMapping(
            method = RequestMethod.DELETE,
            path = "/{id}"
    )
    @ApiResponse(responseCode = "200", description = "Operation succeed.")
    @ApiResponse(responseCode = "401", description = "This template is owned by another CTO.")
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<Long> deleteTemplate(@PathVariable @Nonnull Long id) {
        return ResponseEntity.ok(templateQueryService.deleteTemplateById(id));
    }

}
