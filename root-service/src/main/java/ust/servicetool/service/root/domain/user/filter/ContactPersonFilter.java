package ust.servicetool.service.root.domain.user.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.user.ContactPerson;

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
        sortSpecification
                .on("company", ContactPerson.Fields.company, Company.Fields.name)
                .on("location", ContactPerson.Fields.locations, Location.Fields.name);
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
