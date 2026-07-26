package ust.servicetool.service.root.domain.general.filter;

import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.unit.UnitType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class EquipmentTypeFilter extends GeneralFilter<EquipmentType> {

    private List<UnitType> unitTypes;
    private Boolean deleted;

    {
        sortVariants.put("unitType", List.of(EquipmentType.Fields.unitType));
        sortVariants.put("deleted", List.of(EquipmentType.Fields.deleted));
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
