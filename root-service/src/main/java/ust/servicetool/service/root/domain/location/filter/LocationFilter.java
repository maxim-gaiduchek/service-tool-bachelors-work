package ust.servicetool.service.root.domain.location.filter;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.utils.specification.RootSpecificationBuilder;
import ust.servicetool.service.root.utils.specification.RootSpecificationUserCondition;
import jakarta.persistence.criteria.Expression;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class LocationFilter extends GeneralFilter<Location> {

    private String name;
    private String address;
    private Boolean deleted;
    private List<Long> regionIds;
    private List<Long> companyIds;

    {
        sortVariants.put("name", List.of(Location.Fields.name, "region.name"));
        sortVariants.put("address", List.of(Location.Fields.address));
        sortVariants.put("deleted", List.of(Location.Fields.deleted));
        sortVariants.put("region", List.of("region.name"));
        sortVariants.put("company", List.of("company.name"));
    }

    @Override
    public Specification<Location> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<Location>where()
                .likeIgnoreCase(Location.Fields.name, name)
                .likeIgnoreCase(Location.Fields.address, address)
                .eq(Location.Fields.deleted, deleted)
                .in(BaseEntity.Fields.id, regionIds, Location.Fields.region)
                .in(BaseEntity.Fields.id, companyIds, Location.Fields.company)
                .build()
                .and(generalSpecification);
    }

    public Specification<Location> buildSpecification(Long userId, Role userRole) {
        var generalSpecification = buildSpecification();
        return RootSpecificationBuilder.<Location>where()
                .applyUserFilters(userId, userRole, List.of(
                        RootSpecificationUserCondition.unrestrictedOnRoles(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_SERVICE_COORDINATOR,
                                (workerRoot, locationRoot, query, builder) -> {
                                    Expression<Region> locationRegion = locationRoot.get(Location.Fields.region);
                                    Expression<Collection<Region>> workerRegions = workerRoot.get(Worker.Fields.regions);
                                    return builder.isMember(locationRegion, workerRegions);
                                }
                        ),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_COMPANY_CONTACT_PERSON,
                                (contactPersonRoot, locationRoot, query, builder) -> {
                                    Expression<Collection<Location>> contactPersonLocations = contactPersonRoot.get(ContactPerson.Fields.locations);
                                    return builder.isMember(locationRoot, contactPersonLocations);
                                }
                        )
                ))
                .build()
                .and(generalSpecification);
    }
}
