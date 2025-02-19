package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.Site;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SiteRepository extends JpaRepository<Site, Long> {
    Optional<Site> findSiteByName(String name);
}