package ust.servicetool.service.root.domain.unit;

import jakarta.persistence.FetchType;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.location.Location;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "unit")
@Inheritance(strategy = InheritanceType.JOINED)
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
@FieldNameConstants
public class Unit extends BaseEntity {

    @Column(name = "serial_number")
    private String serialNumber;
    @Column(name = "model")
    private String model;
    @Column(name = "year_of_production")
    private Integer yearOfProduction;
    @Column(name = "type", insertable = false, updatable = false)
    @Enumerated(EnumType.STRING)
    private UnitType type;
    @Column(name = "description")
    private String description;
    @Column(name = "deleted")
    private Boolean deleted;

    @ManyToOne
    @JoinColumn(name = "manufacturer_id")
    private Manufacturer manufacturer;
    @ManyToOne
    @JoinColumn(name = "equipment_type_id")
    private EquipmentType equipmentType;

    @OneToMany(mappedBy = "unit", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UnitDocument> documents;

    @ManyToOne
    @JoinTable(
            name = "unit_to_location",
            joinColumns = @JoinColumn(name = "unit_id"),
            inverseJoinColumns = @JoinColumn(name = "location_id")
    )
    private Location location;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinTable(
            name = "unit_to_contract",
            joinColumns = @JoinColumn(name = "unit_id"),
            inverseJoinColumns = @JoinColumn(name = "contract_id")
    )
    private Contract contract;

    public List<UnitDocument> getDocuments() {
        if (documents == null) {
            documents = new ArrayList<>();
        }
        return documents;
    }
}
