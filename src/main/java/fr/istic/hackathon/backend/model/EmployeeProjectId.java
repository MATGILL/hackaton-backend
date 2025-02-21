package fr.istic.hackathon.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

@Getter
@Setter
@Embeddable
public class EmployeeProjectId {

    @Column(name = "fk_id_profile_employee", nullable = false)
    private Long profileEmployeeId;

    @Column(name = "fk_id_project", nullable = false)
    private Long projectId;

    public EmployeeProjectId() {

    }

    public EmployeeProjectId(Long profileEmployeeId, Long projectId) {
        this.profileEmployeeId = profileEmployeeId;
        this.projectId = projectId;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        EmployeeProjectId that = (EmployeeProjectId) o;
        return getProfileEmployeeId() != null && Objects.equals(getProfileEmployeeId(), that.getProfileEmployeeId())
                && getProjectId() != null && Objects.equals(getProjectId(), that.getProjectId());
    }

    @Override
    public final int hashCode() {
        return Objects.hash(profileEmployeeId, projectId);
    }
}