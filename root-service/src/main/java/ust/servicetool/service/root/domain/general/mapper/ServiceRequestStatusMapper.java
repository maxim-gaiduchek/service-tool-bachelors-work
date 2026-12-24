package ust.servicetool.service.root.domain.general.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusSearchRequestDto;
import ust.servicetool.service.root.domain.general.filter.ServiceRequestStatusFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class)
public interface ServiceRequestStatusMapper {

    ServiceRequestStatusDto toDto(ServiceRequestStatus serviceRequestStatus);

    List<ServiceRequestStatusDto> toDtos(List<ServiceRequestStatus> serviceRequestStatuses);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    ServiceRequestStatus toEntity(ServiceRequestStatusDto serviceRequestStatusDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "names", source = "names")
    @Mapping(target = "descriptions", source = "descriptions")
    @Mapping(target = "defaultFlag", source = "defaultFlag")
    @Mapping(target = "emergencyFlag", source = "emergencyFlag")
    void update(@MappingTarget ServiceRequestStatus serviceRequestStatusToUpdate, ServiceRequestStatusDto serviceRequestStatusUpdateFrom);

    ServiceRequestStatusFilter requestToFilter(ServiceRequestStatusSearchRequestDto requestDto);
}
