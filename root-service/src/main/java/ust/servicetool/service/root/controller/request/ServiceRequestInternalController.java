package ust.servicetool.service.root.controller.request;

import ust.servicetool.common.security.endpoint.annotation.TechnicalEndpoint;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestDto;
import ust.servicetool.service.root.domain.request.mapper.ServiceRequestMapper;
import ust.servicetool.service.root.domain.request.service.ServiceRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/service-requests/internal")
@RequiredArgsConstructor
@TechnicalEndpoint
public class ServiceRequestInternalController {

    private final ServiceRequestService serviceRequestService;
    private final ServiceRequestMapper serviceRequestMapper;

    @GetMapping("/{id}")
    public ServiceRequestDto getAllById(@PathVariable Long id) {
        var serviceRequest = serviceRequestService.getByIdOrThrow(id);
        return serviceRequestMapper.toDto(serviceRequest);
    }

    @GetMapping
    public List<ServiceRequestDto> getAllById(@RequestParam List<Long> ids) {
        var serviceRequests = serviceRequestService.getAllByIdsOrThrow(ids);
        return serviceRequestMapper.toDtos(serviceRequests);
    }

    @GetMapping("/{id}/users")
    public ServiceRequestUsersDto getAllUsersRelatedToServiceRequest(@PathVariable Long id) {
        return serviceRequestService.findAllUsersRelatedToServiceRequest(id);
    }
}
