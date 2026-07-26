package ust.servicetool.service.root.domain.unit.component.filter;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;
import ust.servicetool.service.root.domain.unit.filter.UnitFilter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ForkliftComponentFilter extends UnitFilter<ForkliftComponent> {

    private List<Long> forkliftIds;

    {
        sortVariants.put("forklift", List.of("forklift.serialNumber"));
    }

    @Override
    public Specification<ForkliftComponent> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<ForkliftComponent>where()
                .in(BaseEntity.Fields.id, forkliftIds, ForkliftComponent.Fields.forklift)
                .build()
                .and(generalSpecification);
    }
}
