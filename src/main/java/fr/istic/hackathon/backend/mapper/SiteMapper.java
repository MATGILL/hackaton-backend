package fr.istic.hackathon.backend.mapper;

import fr.istic.hackathon.backend.model.Site;
import fr.istic.hackathon.backend.model.dto.SiteDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SiteMapper {
    SiteDto toDto(Site site);

    Site toEntity(SiteDto siteDto);
}
