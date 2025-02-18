package fr.istic.hackathon.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class EmployeeProjectId {

    @Column(name = "fk_id_employee", nullable = false)
    private Long employeeId;

    @Column(name = "fk_id_project", nullable = false)
    private Long projectId;
}