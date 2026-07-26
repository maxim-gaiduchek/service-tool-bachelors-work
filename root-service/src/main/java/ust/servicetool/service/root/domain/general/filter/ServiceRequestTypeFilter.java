package ust.servicetool.service.root.domain.general.filter;

import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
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
public class ServiceRequestTypeFilter extends GeneralFilter<ServiceRequestType> {

    private Boolean deleted;

    {
        sortVariants.put("deleted", List.of(ServiceRequestType.Fields.deleted));
    }

    @Override
    public Specification<ServiceRequestType> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<ServiceRequestType>where()
                .eq(EquipmentType.Fields.deleted, deleted)
                .build()
                .and(generalSpecification);
    }
}
