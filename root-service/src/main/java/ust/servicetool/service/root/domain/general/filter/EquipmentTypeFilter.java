package ust.servicetool.service.root.domain.general.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class EquipmentTypeFilter extends GeneralFilter<EquipmentType> {

    private List<UnitType> unitTypes;
    private Boolean deleted;

    {
        sortSpecification
                .on("unitType", EquipmentType.Fields.unitType)
                .on("deleted", EquipmentType.Fields.deleted)
                .onJsonb("name", EquipmentType.Fields.names);
    }

    @Override
    public Specification<EquipmentType> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<EquipmentType>where()
                .in(EquipmentType.Fields.unitType, unitTypes)
                .eq(EquipmentType.Fields.deleted, deleted)
                .build()
                .and(generalSpecification);
    }
}
