package ust.servicetool.service.root.domain.unit.forklift.filter;

import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.unit.filter.UnitFilter;
import ust.servicetool.service.root.domain.unit.forklift.Forklift;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ForkliftFilter extends UnitFilter<Forklift> {

    private BigDecimal operatingHoursMin;
    private BigDecimal operatingHoursMax;

    {
        sortVariants.put("operatingHours", List.of(Forklift.Fields.operatingHours));
    }

    @Override
    public Specification<Forklift> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<Forklift>where()
                .gte(Forklift.Fields.operatingHours, operatingHoursMin)
                .lte(Forklift.Fields.operatingHours, operatingHoursMax)
                .build()
                .and(generalSpecification);
    }
}
