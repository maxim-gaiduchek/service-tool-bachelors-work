package ust.servicetool.service.root.domain.exception.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.error.dto.param.NamedBaseEntityErrorParamDto;
import ust.servicetool.common.services.domain.error.mapper.AbstractErrorParamMapper;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.exception.dto.param.ContractErrorParamDto;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.general.exception.dto.param.EquipmentTypeErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ManufacturerErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ModelErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ServiceRequestStatusErrorParamDto;
import ust.servicetool.service.root.domain.general.exception.dto.param.ServiceRequestTypeErrorParamDto;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.exception.dto.param.LocationErrorParamDto;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.exception.dto.param.ServiceRequestErrorParamDto;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.exception.dto.param.UnitErrorParamDto;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.exception.dto.param.UserErrorParamDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = DefaultMapperConfiguration.class)
public abstract class ErrorParamMapper extends AbstractErrorParamMapper {

    @Override
    protected void beforeInit() {
        register(ServiceRequest.class, this::mapServiceRequestToParamDto);

        register(Unit.class, this::mapUnitToParamDto);
        register(Contract.class, this::mapContractToParamDto);

        register(Manufacturer.class, this::mapManufacturerToParamDto);
        register(Model.class, this::mapModelToParamDto);
        register(EquipmentType.class, this::mapEquipmentTypeToParamDto);

        register(ServiceRequestType.class, this::mapServiceRequestTypeToParamDto);
        register(ServiceRequestStatus.class, this::mapServiceRequestStatusToParamDto);

        register(Location.class, this::mapLocationToParamDto);
        register(Region.class, this::mapRegionToParamDto);

        register(Company.class, this::mapCompanyToParamDto);

        register(User.class, this::mapUserToParamDto);
    }

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "requestType", source = "requestType")
    @Mapping(target = "requestStatus", source = "requestStatus")
    protected abstract ServiceRequestErrorParamDto mapServiceRequestToParamDto(ServiceRequest serviceRequest);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "serialNumber", source = "serialNumber")
    @Mapping(target = "model", source = "model")
    @Mapping(target = "unitType", source = "type")
    @Mapping(target = "deleted", source = "deleted")
    @Mapping(target = "manufacturer", source = "model.manufacturer")
    @Mapping(target = "equipmentType", source = "equipmentType")
    protected abstract UnitErrorParamDto mapUnitToParamDto(Unit unit);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "contractNumber", source = "contractNumber")
    @Mapping(target = "ownershipType", source = "ownershipType")
    @Mapping(target = "contractStartDate", source = "contractStartDate")
    @Mapping(target = "contractEndDate", source = "contractEndDate")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "company", source = "company")
    protected abstract ContractErrorParamDto mapContractToParamDto(Contract contract);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "deleted", source = "deleted")
    @Mapping(target = "unitType", source = "unitType")
    protected abstract ManufacturerErrorParamDto mapManufacturerToParamDto(Manufacturer manufacturer);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "deleted", source = "deleted")
    @Mapping(target = "manufacturer", source = "manufacturer")
    protected abstract ModelErrorParamDto mapModelToParamDto(Model model);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "names", source = "names")
    @Mapping(target = "deleted", source = "deleted")
    @Mapping(target = "unitType", source = "unitType")
    protected abstract EquipmentTypeErrorParamDto mapEquipmentTypeToParamDto(EquipmentType equipmentType);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "names", source = "names")
    @Mapping(target = "deleted", source = "deleted")
    @Mapping(target = "emergencyFlag", source = "emergencyFlag")
    protected abstract ServiceRequestTypeErrorParamDto mapServiceRequestTypeToParamDto(
            ServiceRequestType serviceRequestType);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "names", source = "names")
    @Mapping(target = "deleted", source = "deleted")
    @Mapping(target = "statusGroup", source = "statusGroup")
    @Mapping(target = "defaultFlag", source = "defaultFlag")
    @Mapping(target = "emergencyFlag", source = "emergencyFlag")
    protected abstract ServiceRequestStatusErrorParamDto mapServiceRequestStatusToParamDto(
            ServiceRequestStatus serviceRequestStatus);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "deleted", source = "deleted")
    @Mapping(target = "region", source = "region")
    @Mapping(target = "company", source = "company")
    protected abstract LocationErrorParamDto mapLocationToParamDto(Location location);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "deleted", source = "deleted")
    protected abstract NamedBaseEntityErrorParamDto mapRegionToParamDto(Region region);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "deleted", source = "deleted")
    protected abstract NamedBaseEntityErrorParamDto mapCompanyToParamDto(Company company);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "middleName", source = "middleName")
    @Mapping(target = "roles", source = "roles")
    @Mapping(target = "deleted", source = "deleted")
    protected abstract UserErrorParamDto mapUserToParamDto(User user);
}
