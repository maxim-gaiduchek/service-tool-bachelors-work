package ust.servicetool.service.root.domain.unit.filter;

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
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.filter.GeneralSecurityFilter;
import ust.servicetool.service.root.utils.specification.RootSpecificationBuilder;
import ust.servicetool.service.root.utils.specification.RootSpecificationUserCondition;

import java.util.Collection;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UnitFilter<T extends Unit> extends GeneralSecurityFilter<T> {

    private String serialNumber;
    private String model;
    private Integer yearOfProductionMin;
    private Integer yearOfProductionMax;
    private Boolean deleted;
    private List<Long> modelIds;
    private List<Long> manufacturerIds;
    private List<Long> equipmentTypeIds;
    private List<Long> contractIds;
    private List<Long> locationIds;
    private List<Long> regionIds;
    private List<Long> companyIds;

    {
        sortSpecification
                .on("serialNumber", Unit.Fields.serialNumber)
                .on("model", Unit.Fields.model, Model.Fields.name)
                .on("yearOfProduction", Unit.Fields.yearOfProduction)
                .on("deleted", Unit.Fields.deleted)
                .on("manufacturer", List.of(
                        EntityFieldPath.buildJoinAndGet(Unit.Fields.model, Model.Fields.manufacturer,
                                Manufacturer.Fields.name),
                        EntityFieldPath.buildJoinAndGet(Unit.Fields.model, Model.Fields.manufacturer,
                                Manufacturer.Fields.unitType)
                ))
                .onJsonb("equipmentType", Unit.Fields.equipmentType, EquipmentType.Fields.names)
                .on("equipmentType", Unit.Fields.equipmentType, EquipmentType.Fields.unitType)
                .on("contract", Unit.Fields.contract, Contract.Fields.contractNumber)
                .on("location", List.of(
                        EntityFieldPath.buildJoinAndGet(Unit.Fields.location, Location.Fields.name),
                        EntityFieldPath.buildJoinAndGet(Unit.Fields.location, Location.Fields.region, Region.Fields.name),
                        EntityFieldPath.buildJoinAndGet(Unit.Fields.location, Location.Fields.company, Company.Fields.name)
                ))
                .on("region", List.of(
                        EntityFieldPath.buildJoinAndGet(Unit.Fields.location, Location.Fields.region, Region.Fields.name),
                        EntityFieldPath.buildJoinAndGet(Unit.Fields.location, Location.Fields.company, Company.Fields.name)
                ))
                .on("company", Unit.Fields.location, Location.Fields.company, Company.Fields.name);
    }

    @Override
    public Specification<T> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<T>where()
                .likeIgnoreCase(Unit.Fields.serialNumber, serialNumber)
                .likeIgnoreCase(Model.Fields.name, model, Unit.Fields.model)
                .gte(Unit.Fields.yearOfProduction, yearOfProductionMin)
                .lte(Unit.Fields.yearOfProduction, yearOfProductionMax)
                .eq(Unit.Fields.deleted, deleted)
                .in(BaseEntity.Fields.id, modelIds, Unit.Fields.model)
                .in(BaseEntity.Fields.id, manufacturerIds, Unit.Fields.model, Model.Fields.manufacturer)
                .in(BaseEntity.Fields.id, equipmentTypeIds, Unit.Fields.equipmentType)
                .in(BaseEntity.Fields.id, contractIds, Unit.Fields.contract)
                .in(BaseEntity.Fields.id, locationIds, Unit.Fields.location)
                .in(BaseEntity.Fields.id, regionIds, Unit.Fields.location, Location.Fields.region)
                .in(BaseEntity.Fields.id, companyIds, Unit.Fields.location, Location.Fields.company)
                .build()
                .and(generalSpecification);
    }

    @Override
    public Specification<T> buildSpecification(Long userId, Role userRole) {
        var generalSpecification = buildSpecification();
        return RootSpecificationBuilder.<T>where()
                .applyUserFilters(userId, userRole, List.of(
                        RootSpecificationUserCondition.unrestrictedOnRoles(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_SERVICE_COORDINATOR,
                                (workerRoot, unitRoot, query, builder) -> {
                                    Expression<Region> unitRegion = unitRoot.join(Unit.Fields.location)
                                            .get(Location.Fields.region);
                                    Expression<Collection<Region>> workerRegions = workerRoot.get(Worker.Fields.regions);
                                    return builder.isMember(unitRegion, workerRegions);
                                }
                        ),
                        RootSpecificationUserCondition.onHasRole(
                                Role.ROLE_COMPANY_CONTACT_PERSON,
                                (contactPersonRoot, unitRoot, query, builder) -> {
                                    Expression<Location> unitLocation = unitRoot.get(Unit.Fields.location);
                                    Expression<Collection<Location>> contractPersonLocations = contactPersonRoot
                                            .get(ContactPerson.Fields.locations);
                                    return builder.isMember(unitLocation, contractPersonLocations);
                                }
                        )
                ))
                .build()
                .and(generalSpecification);
    }
}
