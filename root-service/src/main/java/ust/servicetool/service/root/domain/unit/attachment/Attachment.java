package ust.servicetool.service.root.domain.unit.attachment;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.truck.Truck;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "attachment")
@PrimaryKeyJoinColumn(name = "unit_id")
@DiscriminatorValue(UnitType.ATTACHMENT_TYPE)
@FieldNameConstants
public class Attachment extends Unit {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinTable(
            name = "truck_to_attachment",
            joinColumns = @JoinColumn(name = "attachment_id", insertable = false, updatable = false),
            inverseJoinColumns = @JoinColumn(name = "truck_id", insertable = false, updatable = false)
    )
    private Truck truck;
}
