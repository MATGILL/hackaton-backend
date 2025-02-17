package fr.istic.hackathon.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "template_query_profile")
public class TemplateQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id_template", nullable = false)
    private Long id;

    @Column(name = "id_cto", nullable = false)
    private Long idCTO;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private EXPERIENCE min_expected_experience;

    private Date startDate;

    private Date endDate;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "template_query_skill",
            joinColumns = @JoinColumn(name = "template_query_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private List<Skill> skills;
}