package ust.servicetool.service.root.domain.request.filter;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.unit.Unit;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ServiceRequestFilter extends GeneralFilter<ServiceRequest> {

    private LocalDate preferredExecutionDateMin;
    private LocalDate preferredExecutionDateMax;
    private LocalTime preferredExecutionTimeMin;
    private LocalTime preferredExecutionTimeMax;
    private List<Long> requestTypeIds;
    private List<Long> requestStatusIds;
    private List<ServiceRequestStatusGroup> requestStatusGroups;
    private List<Long> unitIds;
    private List<Long> locationIds;
    private List<Long> regionIds;
    private List<Long> companyIds;
    private List<Long> createdByContactPersonIds;

    {
        sortVariants.put("preferredExecutionDateTime", List.of(ServiceRequest.Fields.preferredExecutionDate,
                ServiceRequest.Fields.preferredExecutionTime));
        sortVariants.put("requestType", List.of("requestType.names"));
        sortVariants.put("requestStatus", List.of("requestStatus.names"));
        sortVariants.put("requestStatusGroups", List.of("requestStatus.statusGroup"));
        sortVariants.put("unit", List.of("units.serialNumber"));
        sortVariants.put("createdByContactPerson", List.of("createdByContactPerson.lastName",
                "createdByContactPerson.firstName", "createdByContactPerson.middleName"));
    }

    @Override
    public Specification<ServiceRequest> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<ServiceRequest>where()
                .gte(ServiceRequest.Fields.preferredExecutionDate, preferredExecutionDateMin)
                .lte(ServiceRequest.Fields.preferredExecutionDate, preferredExecutionDateMax)
                .gte(ServiceRequest.Fields.preferredExecutionTime, preferredExecutionTimeMin)
                .lte(ServiceRequest.Fields.preferredExecutionTime, preferredExecutionTimeMax)
                .in(BaseEntity.Fields.id, requestTypeIds, ServiceRequest.Fields.requestType)
                .in(BaseEntity.Fields.id, requestStatusIds, ServiceRequest.Fields.requestStatus)
                .in(ServiceRequestStatus.Fields.statusGroup, requestStatusGroups, ServiceRequest.Fields.requestStatus)
                .in(BaseEntity.Fields.id, unitIds, ServiceRequest.Fields.units)
                .in(BaseEntity.Fields.id, locationIds, ServiceRequest.Fields.units, Unit.Fields.location)
                .in(BaseEntity.Fields.id, regionIds, ServiceRequest.Fields.units, Unit.Fields.location,
                        Location.Fields.region)
                .in(BaseEntity.Fields.id, companyIds, ServiceRequest.Fields.units, Unit.Fields.location,
                        Location.Fields.company)
                .in(BaseEntity.Fields.id, createdByContactPersonIds, ServiceRequest.Fields.createdByContactPerson)
                .build()
                .and(generalSpecification);
    }

    public Specification<ServiceRequest> buildSpecification(Long userId, Role userRole) {
        var generalSpecification = buildSpecification();
        return RootSpecificationBuilder.<ServiceRequest>where()
                .applyUserFilters(userId, userRole, List.of(
                        RootSpecificationUserCondition.unrestrictedOnRoles(Role.ROLE_ADMIN),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_SERVICE_COORDINATOR,
                                (workerRoot, serviceRequestRoot, query, builder) -> {
                                    var unitQuery = query.subquery(Long.class);
                                    var unitRoot = unitQuery.from(Unit.class);
                                    Expression<Collection<Region>> workerRegions =
                                            workerRoot.get(Worker.Fields.regions);
                                    Expression<Collection<Unit>> serviceRequestUnits =
                                            serviceRequestRoot.get(ServiceRequest.Fields.units);
                                    Expression<Region> unitLocationRegion = unitRoot
                                            .get(Unit.Fields.location)
                                            .get(Location.Fields.region);
                                    unitQuery.select(unitRoot.get(BaseEntity.Fields.id))
                                            .where(builder.and(
                                                    builder.isMember(unitRoot, serviceRequestUnits),
                                                    builder.isMember(unitLocationRegion, workerRegions)
                                            ));
                                    return builder.exists(unitQuery);
                                }
                        ),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_COMPANY_CONTACT_PERSON,
                                (contactPersonRoot, serviceRequestRoot, query, builder) -> {
                                    var unitQuery = query.subquery(Long.class);
                                    var unitRoot = unitQuery.from(Unit.class);
                                    Expression<Collection<Location>> contactPersonLocations =
                                            contactPersonRoot.get(ContactPerson.Fields.locations);
                                    Expression<Collection<Unit>> serviceRequestUnits =
                                            serviceRequestRoot.get(ServiceRequest.Fields.units);
                                    Expression<Location> unitLocation =
                                            unitRoot.get(Unit.Fields.location);
                                    unitQuery.select(unitRoot.get(BaseEntity.Fields.id))
                                            .where(builder.and(
                                                    builder.isMember(unitRoot, serviceRequestUnits),
                                                    builder.isMember(unitLocation, contactPersonLocations)
                                            ));
                                    return builder.exists(unitQuery);
                                }
                        )
                ))
                .build()
                .and(generalSpecification);
    }
}
