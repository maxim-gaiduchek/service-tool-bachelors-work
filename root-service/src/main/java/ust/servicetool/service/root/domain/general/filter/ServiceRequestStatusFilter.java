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
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ServiceRequestStatusFilter extends GeneralFilter<ServiceRequestStatus> {

    private Boolean deleted;

    {
        sortSpecification
                .on("deleted", ServiceRequestStatus.Fields.deleted)
                .on("statusGroup", ServiceRequestStatus.Fields.statusGroup)
                .onJsonb("name", ServiceRequestStatus.Fields.names);
    }

    @Override
    public Specification<ServiceRequestStatus> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<ServiceRequestStatus>where()
                .eq(EquipmentType.Fields.deleted, deleted)
                .build()
                .and(generalSpecification);
    }
}
