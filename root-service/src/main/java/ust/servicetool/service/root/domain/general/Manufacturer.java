package ust.servicetool.service.root.domain.general;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.unit.UnitType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "manufacturer")
@FieldNameConstants
public class Manufacturer extends BaseEntity {

    @Column(name = "name")
    private String name;
    @Column(name = "unit_type")
    @Enumerated(EnumType.STRING)
    private UnitType unitType;
    @Column(name = "description")
    private String description;
    @Column(name = "deleted")
    private Boolean deleted;
}
