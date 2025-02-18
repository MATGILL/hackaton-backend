package fr.istic.hackathon.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "skill")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id_skill", nullable = false)
    private Long id;

    @Column(name = "keyword", nullable = false)
    private String keyword;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "employee_with_skills",
            joinColumns = @JoinColumn(name = "id_skill"),
            inverseJoinColumns = @JoinColumn(name = "id_profile_employee")
    )
    private List<ProfileEmployee> profileEmployees;
}