package fr.istic.hackathon.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "employee_with_project")
public class EmployeeProject {

  @EmbeddedId
  private EmployeeProjectId id;

  @ManyToOne(fetch = FetchType.LAZY)
  @MapsId("employeeId")
  @JoinColumn(name = "fk_employee")
  private ProfileEmployee employee;

  @ManyToOne(fetch = FetchType.LAZY)
  @MapsId("projectId")
  @JoinColumn(name = "fk_project")
  private Project project;

  @Column(name = "working_start_date")
  private Date workingStartDate;

  @Column(name = "working_end_date")
  private Date workingEndDate;
}