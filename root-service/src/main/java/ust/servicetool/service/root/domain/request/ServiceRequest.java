package ust.servicetool.service.root.domain.request;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.user.ContactPerson;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "service_request")
@FieldNameConstants
public class ServiceRequest extends BaseEntity {

    @Column(name = "issue_description")
    private String issueDescription;
    @Column(name = "preferred_execution_date")
    private LocalDate preferredExecutionDate;
    @Column(name = "preferred_execution_time")
    private LocalTime preferredExecutionTime;
    @Column(name = "result_comment")
    private String resultComment;

    @ManyToOne
    @JoinColumn(name = "service_request_type_id")
    private ServiceRequestType requestType;
    @ManyToOne
    @JoinColumn(name = "service_request_status_id")
    private ServiceRequestStatus requestStatus;

    @ManyToMany
    @BatchSize(size = 100)
    @JoinTable(
            name = "service_request_to_unit",
            joinColumns = @JoinColumn(name = "service_request_id"),
            inverseJoinColumns = @JoinColumn(name = "unit_id")
    )
    private List<Unit> units;
    @ManyToOne
    @JoinColumn(name = "created_by_contact_person_id")
    private ContactPerson createdByContactPerson;

    public List<Unit> getUnits() {
        if (units == null) {
            units = new ArrayList<>();
        }
        return units;
    }
}
