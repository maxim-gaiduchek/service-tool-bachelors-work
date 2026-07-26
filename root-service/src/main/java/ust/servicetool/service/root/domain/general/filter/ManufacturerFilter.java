package ust.servicetool.service.root.domain.general.filter;

import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.general.Manufacturer;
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
public class ManufacturerFilter extends GeneralFilter<Manufacturer> {

    private String name;
    private List<UnitType> unitTypes;
    private Boolean deleted;

    {
        sortVariants.put("name", List.of(Manufacturer.Fields.name));
        sortVariants.put("unitType", List.of(Manufacturer.Fields.unitType));
        sortVariants.put("deleted", List.of(Manufacturer.Fields.deleted));
    }

    @Override
    public Specification<Manufacturer> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<Manufacturer>where()
                .likeIgnoreCase(Manufacturer.Fields.name, name)
                .in(Manufacturer.Fields.unitType, unitTypes)
                .eq(Manufacturer.Fields.deleted, deleted)
                .build()
                .and(generalSpecification);
    }
}
