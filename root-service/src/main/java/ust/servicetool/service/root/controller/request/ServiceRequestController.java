package ust.servicetool.service.root.controller.request;

import ust.servicetool.service.root.controller.request.api.ServiceRequestApi;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestSearchRequestDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestSearchResultDto;
import ust.servicetool.service.root.domain.request.mapper.ServiceRequestMapper;
import ust.servicetool.service.root.domain.request.service.ServiceRequestService;
import ust.servicetool.service.root.domain.request.validation.group.ServiceRequestCreateEmergencyGroup;
import ust.servicetool.service.root.domain.request.validation.group.ServiceRequestUpdateStatusGroup;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ServiceRequestController implements ServiceRequestApi {

    private final ServiceRequestService serviceRequestService;
    private final ServiceRequestMapper serviceRequestMapper;

    @Override
    public ServiceRequestDto get(Long id) {
        var serviceRequest = serviceRequestService.getByIdOrThrow(id);
        return serviceRequestMapper.toDto(serviceRequest);
    }

    @Override
    public ServiceRequestSearchResultDto search(ServiceRequestSearchRequestDto searchRequestDto) {
        var filter = serviceRequestMapper.requestToFilter(searchRequestDto);
        return serviceRequestService.findAll(filter);
    }

    @Override
    public ServiceRequestDto create(ServiceRequestDto serviceRequestDto) {
        var serviceRequest = serviceRequestService.create(serviceRequestDto);
        return serviceRequestMapper.toDto(serviceRequest);
    }

    @PostMapping("/emergencies")
    public ServiceRequestDto createEmergency(@RequestBody @Validated({ServiceRequestCreateEmergencyGroup.class}) ServiceRequestDto serviceRequestDto) {
        var serviceRequest = serviceRequestService.createEmergency(serviceRequestDto);
        return serviceRequestMapper.toDto(serviceRequest);
    }

    @Override
    public ServiceRequestDto update(Long id, ServiceRequestDto serviceRequestDto) {
        var serviceRequest = serviceRequestService.update(id, serviceRequestDto);
        return serviceRequestMapper.toDto(serviceRequest);
    }

    @PutMapping("/{id}/statuses")
    public ServiceRequestDto updateStatus(@PathVariable Long id,
                                          @RequestBody @Validated({ServiceRequestUpdateStatusGroup.class}) ServiceRequestDto serviceRequestDto) {
        var serviceRequest = serviceRequestService.updateStatus(id, serviceRequestDto);
        return serviceRequestMapper.toDto(serviceRequest);
    }

    @PutMapping("/{id}/close")
    public ServiceRequestDto close(@PathVariable Long id,
                                   @RequestBody @Validated({ServiceRequestUpdateStatusGroup.class}) ServiceRequestDto serviceRequestDto) {
        var serviceRequest = serviceRequestService.close(id, serviceRequestDto);
        return serviceRequestMapper.toDto(serviceRequest);
    }
}
