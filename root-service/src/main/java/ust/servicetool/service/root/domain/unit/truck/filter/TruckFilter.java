package ust.servicetool.service.root.domain.unit.truck.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.unit.filter.UnitFilter;
import ust.servicetool.service.root.domain.unit.truck.Truck;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class TruckFilter extends UnitFilter<Truck> {

    private Long operatingHoursMin;
    private Long operatingHoursMax;

    {
        sortSpecification
                .on("operatingHours", Truck.Fields.operatingHours);
    }

    @Override
    public Specification<Truck> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<Truck>where()
                .gte(Truck.Fields.operatingHours, operatingHoursMin)
                .lte(Truck.Fields.operatingHours, operatingHoursMax)
                .build()
                .and(generalSpecification);
    }
}
