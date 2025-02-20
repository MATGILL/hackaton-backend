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

}
