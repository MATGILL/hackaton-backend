package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.TemplateQuery;
import fr.istic.hackathon.backend.model.dto.query.CreateTemplateQueryDto;
import fr.istic.hackathon.backend.model.dto.query.TemplateQueryDto;
import fr.istic.hackathon.backend.repository.SkillsRepository;
import fr.istic.hackathon.backend.repository.TemplateQueryRepository;
import fr.istic.hackathon.backend.service.TemplateQueryService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class TemplateQueryServiceImpl implements TemplateQueryService {

    private final TemplateQueryRepository templateQueryRepository;
    private final SkillsRepository skillsRepository;


    @Override
    public List<TemplateQueryDto> getTemplates() {
        String ctoId = getCtoId();
        return templateQueryRepository.findTemplateQueriesByIdCTO(ctoId).stream()
                .map(TemplateQuery::toDto)
                .toList();
    }

    @Override
    public TemplateQueryDto deleteTemplate(Long id) {
        String ctoId = getCtoId();
        Optional<TemplateQuery> deletedTemplate = templateQueryRepository.deleteByIdAndIdCTO(id, ctoId);
        if (deletedTemplate.isEmpty()) {
            if(templateQueryRepository.existsById(id)) {
                throw new HttpServerErrorException(HttpStatus.UNAUTHORIZED, "CTO id in token doesn't match the cto that own this template.");
            } else {
                throw new HttpServerErrorException(HttpStatus.NOT_FOUND);
            }
        } else {
            return  deletedTemplate.get().toDto();
        }
    }

    @Override
    public TemplateQueryDto getTemplateById(Long id) {
        Optional<TemplateQuery> templateQuery = templateQueryRepository.findById(id);

        String ctoId = getCtoId();
        if(templateQuery.isEmpty()) {
            throw new HttpServerErrorException(HttpStatus.NOT_FOUND);
        } else {
            TemplateQuery template = templateQuery.get();
            if (template.getIdCTO().equals(ctoId)) {
                return template.toDto();
            } else {
                throw new HttpServerErrorException(HttpStatus.UNAUTHORIZED, "CTO token id don't match the template cto id.");
            }
        }
    }

    @Override
    public TemplateQueryDto createTemplate(CreateTemplateQueryDto dto) {
        String ctoId = getCtoId();
        List<Skill> skills = skillsRepository.getSkillByKeywordIn(dto.skills());
        TemplateQuery template = templateQueryRepository.save(new TemplateQuery(dto, ctoId, skills));
        return template.toDto();
    }


    private String getCtoId() {
        String ctoId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (ctoId == null) {
            throw new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR, "JWT user id is null.");
        }
        return ctoId;
    }

}
