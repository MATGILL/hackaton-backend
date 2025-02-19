package fr.istic.hackathon.backend.repository;

import fr.istic.hackathon.backend.model.TemplateQuery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TemplateQueryRepository extends JpaRepository<TemplateQuery, Long> {
    List<TemplateQuery> findTemplateQueriesByIdCTO(String idCTO);

    Optional<TemplateQuery> deleteByIdAndIdCTO(Long id, String idCTO);

}