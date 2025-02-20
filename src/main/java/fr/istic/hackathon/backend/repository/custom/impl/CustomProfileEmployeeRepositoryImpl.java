package fr.istic.hackathon.backend.repository.custom.impl;

import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.repository.custom.CustomProfileEmployeeRepository;
import fr.istic.hackathon.backend.transformer.impl.ProfileEmployeeDtoTransformer;
import jakarta.annotation.Nonnull;
import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import org.hibernate.query.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class CustomProfileEmployeeRepositoryImpl implements CustomProfileEmployeeRepository {
    private final EntityManager entityManager;


    @Nonnull
    @Override
    public Optional<ProfileEmployeeDto> getDtoById(Long id) {
        final ProfileEmployeeDtoTransformer profileEmployeeDtoTransformer = new ProfileEmployeeDtoTransformer();

        @SuppressWarnings("SqlDialectInspection") final String query = """
            SELECT 
                pe.id_profile_employee AS id_profile_employee,
                pe.first_name AS firstname,
                pe.last_name AS lastname,
                pe.mail AS mail,
                s.name AS site,
                pe.experience_years AS experience_year,
                sk.keyword AS skill_keyword
            FROM profile_employee pe
            LEFT JOIN employee_with_skill ews ON pe.id_profile_employee = ews.fk_id_profile_employee
            LEFT JOIN skill sk ON ews.fk_id_skill = sk.id_skill
            LEFT JOIN site s ON pe.fk_id_site = s.id_site
            WHERE pe.id_profile_employee = :id
        """;

        //noinspection unchecked,JpaQueryApiInspection
        return Optional.of((ProfileEmployeeDto) entityManager.createNativeQuery(query)
                .setParameter("id", id)
                .unwrap(Query.class)
                .setTupleTransformer(profileEmployeeDtoTransformer)
                .setResultListTransformer(profileEmployeeDtoTransformer)
                .getResultList().getFirst());
    }



    @Nonnull
    @Override
    public Page<ProfileEmployeeDto> findEmployeePageDtoByFullName(String fullName, Pageable pageable) {
        final ProfileEmployeeDtoTransformer profileEmployeeDtoTransformer = new ProfileEmployeeDtoTransformer();

        @SuppressWarnings("SqlDialectInspection") final String query = """
            SELECT 
                pe.id_profile_employee AS id_profile_employee,
                pe.first_name AS firstname,
                pe.last_name AS lastname,
                pe.mail AS mail,
                s.name AS site,
                pe.experience_years AS experience_year,
                sk.keyword AS skill_keyword
            FROM profile_employee pe
            LEFT JOIN employee_with_skill ews ON pe.id_profile_employee = ews.fk_id_profile_employee
            LEFT JOIN skill sk ON ews.fk_id_skill = sk.id_skill
            LEFT JOIN site s ON pe.fk_id_site = s.id_site
            WHERE CONCAT(pe.first_name, ' ', pe.last_name) LIKE :fullName
        """;

        //noinspection unchecked,JpaQueryApiInspection
        List<ProfileEmployeeDto> resultList = entityManager.createNativeQuery(query)
                .setParameter("fullName", "%" + fullName + "%")
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .unwrap(Query.class)
                .setTupleTransformer(profileEmployeeDtoTransformer)
                .setResultListTransformer(profileEmployeeDtoTransformer)
                .getResultList();

        long total = resultList.size();
        return new PageImpl<>(resultList, pageable, total);
    }

    @Nonnull
    @Override
    public Page<ProfileEmployeeDto> findEmployeePageDtoByFirstnameAndLastname(String firstname, String lastname, Pageable pageable) {
        final ProfileEmployeeDtoTransformer profileEmployeeDtoTransformer = new ProfileEmployeeDtoTransformer();

        @SuppressWarnings("SqlDialectInspection") final String query = """
            SELECT 
                pe.id_profile_employee AS id_profile_employee,
                pe.first_name AS firstname,
                pe.last_name AS lastname,
                pe.mail AS mail,
                s.name AS site,
                pe.experience_years AS experience_year,
                sk.keyword AS skill_keyword
            FROM profile_employee pe
            LEFT JOIN employee_with_skill ews ON pe.id_profile_employee = ews.fk_id_profile_employee
            LEFT JOIN skill sk ON ews.fk_id_skill = sk.id_skill
            LEFT JOIN site s ON pe.fk_id_site = s.id_site
            WHERE pe.first_name = :firstname AND pe.last_name = :lastname
        """;

        //noinspection unchecked,JpaQueryApiInspection
        List<ProfileEmployeeDto> resultList = entityManager.createNativeQuery(query)
                .setParameter("firstname", firstname)
                .setParameter("lastname", lastname)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .unwrap(Query.class)
                .setTupleTransformer(profileEmployeeDtoTransformer)
                .setResultListTransformer(profileEmployeeDtoTransformer)
                .getResultList();

        long total = resultList.size();
        return new PageImpl<>(resultList, pageable, total);
    }
}
