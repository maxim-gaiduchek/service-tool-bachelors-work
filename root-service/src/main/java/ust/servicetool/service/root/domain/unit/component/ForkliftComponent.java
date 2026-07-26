package ust.servicetool.service.root.domain.unit.component;

import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.forklift.Forklift;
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

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "forklift_component")
@PrimaryKeyJoinColumn(name = "unit_id")
@DiscriminatorValue(UnitType.FORKLIFT_COMPONENT_TYPE)
@FieldNameConstants
public class ForkliftComponent extends Unit {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinTable(
            name = "forklift_to_forklift_component",
            joinColumns = @JoinColumn(name = "forklift_component_id", insertable = false, updatable = false),
            inverseJoinColumns = @JoinColumn(name = "forklift_id", insertable = false, updatable = false)
    )
    private Forklift forklift;
}
