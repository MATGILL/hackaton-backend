package fr.istic.hackathon.backend.repository.dto;

import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

//FIXME after mathis merged
public interface DTOProfileEmployeeRepository extends JpaRepository<ProfileEmployee, Long> {

    // This method uses a constructor expression to map ProfileEmployee fields into ProfileEmployeeDto.
    // Note: The skillKeywords field is set to null because JPQL does not easily support mapping a collection
    // into a DTO constructor. You may need a native query or a separate query for that.
    @Query("""
            SELECT new fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto(
                p.id,
                p.firstName,
                p.lastName,
                p.mail,
                null,
                p.experienceYears,
                p.site.name
            )
            FROM ProfileEmployee p
            WHERE CONCAT(p.firstName, ' ', p.lastName) LIKE %:fullName%
            """)
    Page<ProfileEmployeeDto> findEmployeePageDtoByFullName(@Param("fullName") String fullName, Pageable pageable);

    // This method searches using two parameters (firstName and lastName) and returns the DTO.
    @Query("""
            SELECT new fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto(
                p.id,
                p.firstName,
                p.lastName,
                p.mail,
                null,
                p.experienceYears,
                p.site.name
            )
            FROM ProfileEmployee p
            WHERE p.firstName = :firstname AND p.lastName = :lastname
            """)
    Page<ProfileEmployeeDto> findEmployeePageDtoByFirstnameAndLastname(
            @Param("firstname") String firstname,
            @Param("lastname") String lastname,
            Pageable pageable);
}
