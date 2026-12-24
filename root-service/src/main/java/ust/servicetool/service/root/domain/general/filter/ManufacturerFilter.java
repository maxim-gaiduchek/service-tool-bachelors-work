package ust.servicetool.service.root.domain.general.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ManufacturerFilter extends GeneralFilter<Manufacturer> {

    private String name;
    private List<UnitType> unitTypes;
    private Boolean deleted;

    {
        sortSpecification
                .on("name", Manufacturer.Fields.name)
                .on("unitType", Manufacturer.Fields.unitType)
                .on("deleted", Manufacturer.Fields.deleted);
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
