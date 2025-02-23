package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.mapper.SiteMapper;
import fr.istic.hackathon.backend.model.Site;
import fr.istic.hackathon.backend.model.dto.SiteDto;
import fr.istic.hackathon.backend.repository.SiteRepository;
import fr.istic.hackathon.backend.service.SiteService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class SiteServiceImpl implements SiteService {

    private final SiteRepository siteRepository;
    private final SiteMapper siteMapper;

    @Override
    public List<SiteDto> getSites() {
        List<Site> sites = siteRepository.findAll();
        return sites.stream().map(siteMapper::toDto).toList();
    }
}
