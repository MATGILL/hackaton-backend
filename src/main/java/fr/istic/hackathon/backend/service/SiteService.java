package fr.istic.hackathon.backend.service;

import fr.istic.hackathon.backend.model.dto.SiteDto;

import java.util.List;

public interface SiteService {

    List<SiteDto> getSites();

}
