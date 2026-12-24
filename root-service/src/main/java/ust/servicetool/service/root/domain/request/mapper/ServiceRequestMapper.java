package ust.servicetool.service.root.domain.request.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.ServiceRequestUnitEmailDto;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestStatusMapper;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestTypeMapper;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestHistoryDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestSearchRequestDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestSearchResultDto;
import ust.servicetool.service.root.domain.request.filter.ServiceRequestFilter;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.mapper.UnitMapper;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.mapper.ContactPersonMapper;
import ust.servicetool.service.root.domain.user.mapper.WorkerMapper;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {UnitMapper.class, ContactPersonMapper.class, WorkerMapper.class, ServiceRequestStatusMapper.class,
                ServiceRequestTypeMapper.class})
public interface ServiceRequestMapper {

    @Mapping(target = "createdByContactPerson", source = "createdByContactPerson", qualifiedByName = "toDto")
    ServiceRequestDto toDto(ServiceRequest serviceRequest);

    @Mapping(target = "createdByContactPerson", source = "createdByContactPerson",
            qualifiedByName = "toDtoWithoutAvatars")
    ServiceRequestDto toDtoWithoutAvatars(ServiceRequest serviceRequest);

    ServiceRequestCommonDto toCommonDto(ServiceRequest serviceRequest);

    ServiceRequestHistoryDto toHistoryDto(ServiceRequest serviceRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "resultComment", ignore = true)
    @Mapping(target = "requestType", ignore = true)
    @Mapping(target = "requestStatus", ignore = true)
    @Mapping(target = "units", ignore = true)
    @Mapping(target = "createdByContactPerson", ignore = true)
    ServiceRequest toEntity(ServiceRequestDto serviceRequestDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "issueDescription", source = "issueDescription")
    @Mapping(target = "preferredExecutionDate", source = "preferredExecutionDate")
    @Mapping(target = "preferredExecutionTime", source = "preferredExecutionTime")
    @Mapping(target = "resultComment", source = "resultComment")
    void update(@MappingTarget ServiceRequest serviceRequestToUpdate, ServiceRequestDto serviceRequestUpdateFrom);

    ServiceRequestFilter requestToFilter(ServiceRequestSearchRequestDto searchRequestDto);

    ServiceRequestSearchResultDto toSearchResultDto(List<ServiceRequestDto> serviceRequests, Integer currentPage,
                                                    Integer totalPages, Long totalMatches);

    @Mapping(target = "serviceRequest", source = "serviceRequest")
    @Mapping(target = "createdByContactPerson", source = "serviceRequest.createdByContactPerson")
    @Mapping(target = "serviceCoordinators", source = "serviceCoordinators")
    ServiceRequestUsersDto toUsersDto(ServiceRequest serviceRequest, List<Worker> serviceCoordinators);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "to", source = "to")
    @Mapping(target = "serviceRequestId", source = "serviceRequest.id")
    @Mapping(target = "emergency", source = "serviceRequest.requestType.emergencyFlag")
    @Mapping(target = "requestTypeNames", source = "serviceRequest.requestType.names")
    @Mapping(target = "companyName", source = "serviceRequest.createdByContactPerson.company.name")
    @Mapping(target = "units", source = "serviceRequest.units")
    @Mapping(target = "preferredExecutionDate", source = "serviceRequest.preferredExecutionDate")
    @Mapping(target = "preferredExecutionTime", source = "serviceRequest.preferredExecutionTime")
    SendNewServiceRequestEmailRequestDto toNewServiceRequestEmailRequestDto(ServiceRequest serviceRequest, String to);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "unitType", source = "type")
    @Mapping(target = "serialNumber", source = "serialNumber")
    @Mapping(target = "model", source = "model.name")
    @Mapping(target = "locationName", source = "location.name")
    ServiceRequestUnitEmailDto toUnitEmailDto(Unit unit);
}
