package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.controller.TemplateQueryController;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpServerErrorException;

import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
@AllArgsConstructor
@Transactional
public class TemplateQueryServiceImpl implements TemplateQueryService {

    private final Logger logger = Logger.getLogger(TemplateQueryServiceImpl.class.getName());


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
    public Long deleteTemplateById(Long id) {
        String ctoId = getCtoId();
        logger.log(Level.SEVERE, ctoId);

        Optional<TemplateQuery> template = templateQueryRepository.findById(id);

        if(template.isEmpty()) {
            throw new HttpServerErrorException(HttpStatus.NOT_FOUND);
        }

        if(!template.get().getIdCTO().equals(ctoId)) {
            throw new HttpServerErrorException(HttpStatus.UNAUTHORIZED, "CTO id in token doesn't match the cto that own this template.");
        }

        templateQueryRepository.deleteById(id);
        return id;
    }

    @Override
    public TemplateQueryDto getTemplateById(Long id) {
        String ctoId = getCtoId();

        Optional<TemplateQuery> templateOpt = templateQueryRepository.findById(id);
        if(templateOpt.isEmpty()) {
            throw new HttpServerErrorException(HttpStatus.NOT_FOUND);
        }

        TemplateQuery template = templateOpt.get();
        if(!template.getIdCTO().equals(ctoId)) {
            throw new HttpServerErrorException(HttpStatus.UNAUTHORIZED, "CTO id in token doesn't match the cto that own this template.");
        }

        return template.toDto();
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
