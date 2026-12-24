package ust.servicetool.service.root.domain.request.service;

import org.springframework.data.domain.Page;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestDto;
import ust.servicetool.service.root.domain.request.filter.ServiceRequestFilter;

import java.util.List;
import java.util.Optional;

public interface ServiceRequestService {

    Optional<ServiceRequest> findById(Long id);

    ServiceRequest getByIdOrThrow(Long id);

    Page<ServiceRequest> findAll(ServiceRequestFilter filter);

    List<ServiceRequest> findAllByIds(Iterable<Long> ids);

    List<ServiceRequest> getAllByIdsOrThrow(Iterable<Long> ids);

    ServiceRequest create(ServiceRequestDto serviceRequestDto);

    ServiceRequest createEmergency(ServiceRequestDto serviceRequestDto);

    ServiceRequest update(Long id, ServiceRequestDto serviceRequestDto);

    ServiceRequest updateStatus(Long id, ServiceRequestDto serviceRequestDto);

    ServiceRequest close(Long id, ServiceRequestDto serviceRequestDto);

    ServiceRequestUsersDto findAllUsersRelatedToServiceRequest(Long id);
}
