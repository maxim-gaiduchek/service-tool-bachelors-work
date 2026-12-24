package ust.servicetool.service.root.domain.unit.attachment.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.filter.UnitFilter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class AttachmentFilter extends UnitFilter<Attachment> {

    private List<Long> truckIds;

    {
        sortSpecification
                .on("truck", Attachment.Fields.truck, Unit.Fields.serialNumber);
    }

    @Override
    public Specification<Attachment> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<Attachment>where()
                .in(BaseEntity.Fields.id, truckIds, Attachment.Fields.truck)
                .build()
                .and(generalSpecification);
    }
}
