package ust.servicetool.service.root.domain.unit.forklift;

import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "forklift")
@PrimaryKeyJoinColumn(name = "unit_id")
@DiscriminatorValue(UnitType.FORKLIFT_TYPE)
@FieldNameConstants
public class Forklift extends Unit {

    @Column(name = "operating_hours")
    private BigDecimal operatingHours;

    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
            name = "forklift_to_forklift_component",
            joinColumns = @JoinColumn(name = "forklift_id"),
            inverseJoinColumns = @JoinColumn(name = "forklift_component_id")
    )
    private List<ForkliftComponent> components;

    public List<ForkliftComponent> getComponents() {
        if (components == null) {
            components = new ArrayList<>();
        }
        return components;
    }
}
