package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.query.CreateTemplateQueryDto;
import fr.istic.hackathon.backend.model.dto.query.TemplateQueryDto;
import fr.istic.hackathon.backend.service.TemplateQueryService;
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
@AllArgsConstructor
public class TemplateQueryController {

    private final Logger logger = Logger.getLogger(TemplateQueryController.class.getName());
    private final TemplateQueryService templateQueryService;

    @RequestMapping(
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<List<TemplateQueryDto>> getTemplates() {
        return ResponseEntity.ok(templateQueryService.getTemplates());
    }

    @RequestMapping(
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<TemplateQueryDto> createTemplate(@RequestBody @Nonnull CreateTemplateQueryDto dto) {
        return ResponseEntity.ok(templateQueryService.createTemplate(dto));
    }

    @RequestMapping(
            method = RequestMethod.GET,
            path = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<TemplateQueryDto> getTemplate(@PathVariable @Nonnull Long id) {
        return ResponseEntity.ok(templateQueryService.getTemplateById(id));
    }

    @RequestMapping(
            method = RequestMethod.DELETE,
            path = "/{id}"
    )
    @PreAuthorize("hasRole('CTO')")
    public ResponseEntity<Long> deleteTemplate(@PathVariable @Nonnull Long id) {
        return ResponseEntity.ok(templateQueryService.deleteTemplateById(id));
    }

}
