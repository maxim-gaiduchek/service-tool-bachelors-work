package ust.servicetool.service.root.domain.user.filter;

import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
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
public class ContactPersonFilter extends UserFilter<ContactPerson> {

    private List<Long> companyIds;
    private List<Long> locationIds;

    {
        sortVariants.put("company", List.of("company.name"));
        sortVariants.put("location", List.of("locations.name"));
    }

    @Override
    public Specification<ContactPerson> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<ContactPerson>where()
                .in(BaseEntity.Fields.id, companyIds, ContactPerson.Fields.company)
                .in(BaseEntity.Fields.id, locationIds, ContactPerson.Fields.locations)
                .build()
                .and(generalSpecification);
    }
}
