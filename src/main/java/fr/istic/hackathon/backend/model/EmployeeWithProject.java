package fr.istic.hackathon.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "employee_with_project")
public class EmployeeWithProject {

    @EmbeddedId
    private EmployeeProjectId id;

    @Column(name = "working_start_date", nullable = false)
    private LocalDateTime workingStartDate;

    @Column(name = "working_end_date", nullable = false)
    private LocalDateTime workingEndDate;
}