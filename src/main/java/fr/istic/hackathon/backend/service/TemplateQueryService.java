package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.dto.query.CreateTemplateQueryDto;
import fr.istic.hackathon.backend.model.dto.query.TemplateQueryDto;

import java.util.List;

public interface TemplateQueryService {

    List<TemplateQueryDto> getTemplates();

    TemplateQueryDto deleteTemplate(Long id);

    TemplateQueryDto getTemplateById(Long id);

    TemplateQueryDto createTemplate(CreateTemplateQueryDto dto);

}
