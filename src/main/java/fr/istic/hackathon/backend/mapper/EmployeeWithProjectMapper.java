package fr.istic.hackathon.backend.mapper;

import fr.istic.hackathon.backend.model.EmployeeWithProject;
import fr.istic.hackathon.backend.model.dto.EmployeeWithProjectDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmployeeWithProjectMapper {

    EmployeeWithProjectDto toDto(EmployeeWithProject employeeWithProject);

    EmployeeWithProject toEntity(EmployeeWithProjectDto employeeWithProjectDto);
}
