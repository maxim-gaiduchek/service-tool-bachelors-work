package ust.servicetool.service.root.domain.company.filter;

import jakarta.persistence.criteria.Expression;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.filter.GeneralSecurityFilter;
import ust.servicetool.service.root.utils.specification.RootSpecificationBuilder;
import ust.servicetool.service.root.utils.specification.RootSpecificationUserCondition;

import java.util.Collection;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class CompanyFilter extends GeneralSecurityFilter<Company> {

    private String name;
    private String address;
    private String registrationNumber;
    private Boolean deleted;

    {
        sortSpecification
                .on("name", Company.Fields.name)
                .on("address", Company.Fields.address)
                .on("registrationNumber", Company.Fields.registrationNumber)
                .on("deleted", Company.Fields.deleted);
    }

    @Override
    public Specification<Company> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<Company>where()
                .likeIgnoreCase(Company.Fields.name, name)
                .likeIgnoreCase(Company.Fields.address, address)
                .likeIgnoreCase(Company.Fields.registrationNumber, registrationNumber)
                .eq(Company.Fields.deleted, deleted)
                .build()
                .and(generalSpecification);
    }

    @Override
    public Specification<Company> buildSpecification(Long userId, Role userRole) {
        var generalSpecification = buildSpecification();
        return RootSpecificationBuilder.<Company>where()
                .applyUserFilters(userId, userRole, List.of(
                        RootSpecificationUserCondition.unrestrictedOnRoles(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_SERVICE_COORDINATOR,
                                (workerRoot, companyRoot, query, builder) -> {
                                    var locationQuery = query.subquery(Long.class);
                                    var locationRoot = locationQuery.from(Location.class);
                                    Expression<Collection<Region>> workerRegions = workerRoot.get(Worker.Fields.regions);
                                    locationQuery.select(locationRoot.get(BaseEntity.Fields.id))
                                            .where(
                                                    builder.and(
                                                            builder.equal(
                                                                    locationRoot.get(Location.Fields.company),
                                                                    companyRoot
                                                            ),
                                                            builder.isMember(
                                                                    locationRoot.get(Location.Fields.region),
                                                                    workerRegions
                                                            )
                                                    )
                                            );
                                    return builder.exists(locationQuery);
                                }
                        ),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_COMPANY_CONTACT_PERSON,
                                (contactPersonRoot, companyRoot, query, builder) -> {
                                    var locationQuery = query.subquery(Long.class);
                                    var locationRoot = locationQuery.from(Location.class);
                                    Expression<Collection<Location>> contactPersonLocations =
                                            contactPersonRoot.get(ContactPerson.Fields.locations);
                                    locationQuery.select(locationRoot.get(BaseEntity.Fields.id))
                                            .where(
                                                    builder.and(
                                                            builder.equal(
                                                                    locationRoot.get(Location.Fields.company),
                                                                    companyRoot
                                                            ),
                                                            builder.isMember(locationRoot, contactPersonLocations)
                                                    )
                                            );
                                    return builder.exists(locationQuery);
                                }
                        )
                ))
                .build()
                .and(generalSpecification);
    }
}
