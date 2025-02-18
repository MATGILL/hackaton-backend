package fr.istic.hackathon.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "template_query_profile")
public class TemplateQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id_template_query_profile", nullable = false)
    private Long id;

    @Column(name = "id_cto", nullable = false)
    private String idCTO;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "min_expected_experience", nullable = false)
    private ExperienceType minExpectedExperience;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @ManyToMany(fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            })
    @JoinTable(name = "template_query_profile_with_skill",
            joinColumns = @JoinColumn(name = "id_template_query_profile"),
            inverseJoinColumns = @JoinColumn(name = "id_skill"))
    private List<Skill> skills;
}