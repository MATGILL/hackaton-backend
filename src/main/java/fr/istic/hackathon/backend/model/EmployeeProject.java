package fr.istic.hackathon.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "employee_with_project")
public class EmployeeProject {

    @EmbeddedId
    private EmployeeProjectId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("employeeId")
    @JoinColumn(name = "fk_id_employee")
    private ProfileEmployee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("projectId")
    @JoinColumn(name = "fk_id_project")
    private Project project;

    @Column(name = "working_start_date", nullable = false)
    private LocalDateTime workingStartDate;

    @Column(name = "working_end_date", nullable = false)
    private LocalDateTime workingEndDate;
}