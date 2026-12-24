package ust.servicetool.service.root.domain.request.assembler;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import ust.servicetool.common.services.assembler.AbstractDtoAssemblerBuilder;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.service.root.domain.avatar.service.AvatarService;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldService;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestSearchResultDto;
import ust.servicetool.service.root.domain.request.mapper.ServiceRequestMapper;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ServiceRequestDtoAssembler {

    private final ServiceRequestMapper serviceRequestMapper;
    private final CustomFieldService customFieldService;
    private final AvatarService avatarService;

    public List<ServiceRequestDto> toDtos(Collection<ServiceRequest> serviceRequests) {
        return serviceRequestDtosAssembler(serviceRequests)
                .withAvatars()
                .assemble();
    }

    public ServiceRequestSearchResultDto toSearchResultDto(Page<ServiceRequest> page) {
        return serviceRequestSearchResultAssembler(page)
                .withAvatars()
                .withCustomFields()
                .assemble();
    }

    public ServiceRequestDtoAssemblerBuilder<List<ServiceRequestDto>> serviceRequestDtosAssembler(
            Collection<ServiceRequest> serviceRequests) {
        return new ServiceRequestDtoAssemblerBuilder<>(serviceRequests, Function.identity());
    }

    public ServiceRequestDtoAssemblerBuilder<ServiceRequestSearchResultDto> serviceRequestSearchResultAssembler(
            Page<ServiceRequest> page) {
        return new ServiceRequestDtoAssemblerBuilder<>(page.getContent(),
                serviceRequestDtos -> serviceRequestMapper.toSearchResultDto(serviceRequestDtos,
                        page.getNumber() + 1, page.getTotalPages(), page.getTotalElements()));
    }

    public class ServiceRequestDtoAssemblerBuilder<R>
            extends AbstractDtoAssemblerBuilder<ServiceRequest, ServiceRequestDto, R> {

        private Map<Long, Map<AvatarSize, String>> avatarsByUserId;
        private Map<Long, List<CustomFieldDto>> customFieldsByServiceRequestId;

        private ServiceRequestDtoAssemblerBuilder(Collection<ServiceRequest> serviceRequests,
                                                  Function<List<ServiceRequestDto>, R> resultMapper) {
            super(serviceRequests, resultMapper);
        }

        public ServiceRequestDtoAssemblerBuilder<R> withAvatars() {
            var userIds = entities.stream()
                    .map(ServiceRequest::getCreatedByContactPerson)
                    .filter(Objects::nonNull)
                    .map(BaseEntity::getId)
                    .collect(Collectors.toSet());
            avatarsByUserId = avatarService.findAllItemsWithLinksMapsByUserIds(userIds);
            return this;
        }

        public ServiceRequestDtoAssemblerBuilder<R> withCustomFields() {
            var serviceRequestIds = entities.stream()
                    .map(BaseEntity::getId)
                    .toList();
            customFieldsByServiceRequestId = customFieldService.findAllByEntityIds(
                    CustomFieldEntityType.SERVICE_REQUEST, serviceRequestIds);
            return this;
        }

        @Override
        protected ServiceRequestDto assembleDto(ServiceRequest serviceRequest) {
            var serviceRequestDto = serviceRequestMapper.toDtoWithoutAvatars(serviceRequest);
            var contactPersonDto = serviceRequestDto.getCreatedByContactPerson();
            if (contactPersonDto != null) {
                contactPersonDto.setAvatars(getIfLoaded(avatarsByUserId, contactPersonDto.getId(), Map.of()));
            }
            serviceRequestDto.setCustomFields(
                    getIfLoaded(customFieldsByServiceRequestId, serviceRequest.getId(), List.of()));
            return serviceRequestDto;
        }
    }
}
