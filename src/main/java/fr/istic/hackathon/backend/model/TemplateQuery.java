package fr.istic.hackathon.backend.model;

import fr.istic.hackathon.backend.model.dto.query.CreateTemplateQueryDto;
import fr.istic.hackathon.backend.model.dto.query.TemplateQueryDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "template_query_profile")
public class TemplateQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_template_query_profile")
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

    @ManyToMany(fetch = FetchType.EAGER,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE
            })
    @JoinTable(name = "template_query_profile_with_skill",
            joinColumns = @JoinColumn(name = "fk_id_template_query_profile"),
            inverseJoinColumns = @JoinColumn(name = "fk_id_skill"))
    private List<Skill> skills;

    public TemplateQuery() { }

    public TemplateQuery(CreateTemplateQueryDto dto, String ctoId, List<Skill> skills) {
        this.minExpectedExperience = dto.minExpectedExperience();
        this.startDate = dto.startDate();
        this.endDate = dto.endDate();
        this.name = dto.name();
        this.idCTO = ctoId;
        this.skills = skills;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        TemplateQuery that = (TemplateQuery) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode() : getClass().hashCode();
    }

    public TemplateQueryDto toDto() {
        List<String> skillNames = skills.stream()
                .map(Skill::getKeyword)
                .toList();
        return new TemplateQueryDto(id, name, minExpectedExperience, startDate, endDate, skillNames);
    }


}