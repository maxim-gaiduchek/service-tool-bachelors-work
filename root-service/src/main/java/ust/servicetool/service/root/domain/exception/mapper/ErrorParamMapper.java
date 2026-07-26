package ust.servicetool.service.root.domain.exception.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
import ust.servicetool.common.services.domain.error.mapper.AbstractErrorParamMapper;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.exception.dto.param.ContractErrorParamDto;
import ust.servicetool.service.root.domain.exception.dto.param.BaseEntityWithNamesErrorParamDto;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.exception.dto.param.LocationErrorParamDto;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.exception.param.dto.UnitErrorParamDto;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.exception.dto.UserErrorParamDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Map;

@Mapper(config = DefaultMapperConfiguration.class)
public abstract class ErrorParamMapper extends AbstractErrorParamMapper {

    @Override
    protected void beforeInit() {
        register(ServiceRequest.class, this::mapServiceRequestToParamDto);

        register(Unit.class, this::mapUnitToParamDto);
        register(Contract.class, this::mapContractToParamDto);

        register(Manufacturer.class, manufacturer -> mapNamedToParamDto(manufacturer.getId(),
                manufacturer.getName(), manufacturer.getDeleted()));
        register(EquipmentType.class, equipmentType -> mapEntityToParamDtoWithNames(equipmentType.getId(),
                equipmentType.getNames(), equipmentType.getDeleted()));

        register(ServiceRequestType.class, serviceRequestType -> mapEntityToParamDtoWithNames(
                serviceRequestType.getId(), serviceRequestType.getNames(), serviceRequestType.getDeleted()));
        register(ServiceRequestStatus.class, serviceRequestStatus -> mapEntityToParamDtoWithNames(
                serviceRequestStatus.getId(), serviceRequestStatus.getNames(), serviceRequestStatus.getDeleted()));

        register(Location.class, this::mapLocationToParamDto);
        register(Region.class, region -> mapNamedToParamDto(region.getId(), region.getName()));

        register(Company.class, company -> mapNamedToParamDto(company.getId(), company.getName(),
                company.getDeleted()));

        register(User.class, this::mapUserToParamDto);
    }

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    protected abstract BaseEntityErrorParamDto mapServiceRequestToParamDto(ServiceRequest serviceRequest);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "serialNumber", source = "serialNumber")
    @Mapping(target = "model", source = "model")
    @Mapping(target = "manufacturer.id", source = "manufacturer.id")
    @Mapping(target = "manufacturer.name", source = "manufacturer.name")
    @Mapping(target = "manufacturer.deleted", source = "manufacturer.deleted")
    @Mapping(target = "equipmentType", source = "equipmentType")
    protected abstract UnitErrorParamDto mapUnitToParamDto(Unit unit);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "ownershipType", source = "ownershipType")
    @Mapping(target = "contractStartDate", source = "contractStartDate")
    @Mapping(target = "contractEndDate", source = "contractEndDate")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "company.id", source = "company.id")
    @Mapping(target = "company.name", source = "company.name")
    protected abstract ContractErrorParamDto mapContractToParamDto(Contract contract);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "region.id", source = "region.id")
    @Mapping(target = "region.name", source = "region.name")
    protected abstract LocationErrorParamDto mapLocationToParamDto(Location location);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "middleName", source = "middleName")
    protected abstract UserErrorParamDto mapUserToParamDto(User user);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "names", source = "names")
    @Mapping(target = "deleted", source = "deleted")
    protected abstract BaseEntityWithNamesErrorParamDto mapEntityToParamDtoWithNames(Long id,
                                                                                     Map<LanguageCode, String> names,
                                                                                     Boolean deleted);
}
