package ust.servicetool.service.root.domain.contract.filter;

import jakarta.persistence.criteria.Expression;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.specification.EntityFieldPath;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.filter.GeneralSecurityFilter;
import ust.servicetool.service.root.utils.specification.RootSpecificationBuilder;
import ust.servicetool.service.root.utils.specification.RootSpecificationUserCondition;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ContractFilter extends GeneralSecurityFilter<Contract> {

    private String contractNumber;
    private List<UnitOwnershipType> ownershipTypes;
    private LocalDate contractStartDateMin;
    private LocalDate contractStartDateMax;
    private LocalDate contractEndDateMin;
    private LocalDate contractEndDateMax;
    private List<Long> companyIds;

    {
        sortSpecification
                .on("contractNumber", Contract.Fields.contractNumber)
                .on("ownershipType", Contract.Fields.ownershipType)
                .on("contractStartDate", List.of(
                        EntityFieldPath.buildGet(Contract.Fields.contractStartDate),
                        EntityFieldPath.buildGet(Contract.Fields.contractEndDate)
                ))
                .on("contractEndDate", Contract.Fields.contractEndDate)
                .on("company", Contract.Fields.company, Company.Fields.name);
    }

    @Override
    public Specification<Contract> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<Contract>where()
                .likeIgnoreCase(Contract.Fields.contractNumber, contractNumber)
                .in(Contract.Fields.ownershipType, ownershipTypes)
                .gte(Contract.Fields.contractStartDate, contractStartDateMin)
                .lte(Contract.Fields.contractStartDate, contractStartDateMax)
                .gte(Contract.Fields.contractEndDate, contractEndDateMin)
                .lte(Contract.Fields.contractEndDate, contractEndDateMax)
                .in(BaseEntity.Fields.id, companyIds, Contract.Fields.company)
                .build()
                .and(generalSpecification);
    }

    @Override
    public Specification<Contract> buildSpecification(Long userId, Role userRole) {
        var generalContractSpecification = buildSpecification();
        return RootSpecificationBuilder.<Contract>where()
                .applyUserFilters(userId, userRole, List.of(
                        RootSpecificationUserCondition.unrestrictedOnRoles(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_SERVICE_COORDINATOR,
                                (workerRoot, contractRoot, query, builder) -> {
                                    var locationQuery = query.subquery(Long.class);
                                    var locationRoot = locationQuery.from(Location.class);
                                    Expression<Collection<Region>> workerRegions = workerRoot.get(Worker.Fields.regions);
                                    locationQuery.select(locationRoot.get(BaseEntity.Fields.id))
                                            .where(
                                                    builder.and(
                                                            builder.equal(
                                                                    locationRoot.get(Location.Fields.company),
                                                                    contractRoot.get(Contract.Fields.company)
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
                                (contactPersonRoot, contractRoot, query, builder) -> {
                                    var locationQuery = query.subquery(Long.class);
                                    var locationRoot = locationQuery.from(Location.class);
                                    Expression<Collection<Location>> contactPersonLocations =
                                            contactPersonRoot.get(ContactPerson.Fields.locations);
                                    locationQuery.select(locationRoot.get(BaseEntity.Fields.id))
                                            .where(
                                                    builder.and(
                                                            builder.equal(
                                                                    locationRoot.get(Location.Fields.company),
                                                                    contractRoot.get(Contract.Fields.company)
                                                            ),
                                                            builder.isMember(locationRoot, contactPersonLocations)
                                                    )
                                            );
                                    return builder.exists(locationQuery);
                                }
                        )
                ))
                .build()
                .and(generalContractSpecification);
    }
}
