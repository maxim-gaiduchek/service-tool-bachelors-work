package ust.servicetool.service.root.domain.general.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeDto;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeSearchRequestDto;
import ust.servicetool.service.root.domain.general.filter.ServiceRequestTypeFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class)
public interface ServiceRequestTypeMapper {

    ServiceRequestTypeDto toDto(ServiceRequestType serviceRequestType);

    List<ServiceRequestTypeDto> toDtos(List<ServiceRequestType> serviceRequestTypes);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    ServiceRequestType toEntity(ServiceRequestTypeDto serviceRequestTypeDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "names", source = "names")
    @Mapping(target = "descriptions", source = "descriptions")
    @Mapping(target = "emergencyFlag", source = "emergencyFlag")
    void update(@MappingTarget ServiceRequestType serviceRequestTypeToUpdate, ServiceRequestTypeDto serviceRequestTypeUpdateFrom);

    ServiceRequestTypeFilter requestToFilter(ServiceRequestTypeSearchRequestDto requestDto);
}
