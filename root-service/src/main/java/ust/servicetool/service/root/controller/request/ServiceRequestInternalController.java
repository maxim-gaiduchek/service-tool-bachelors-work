package ust.servicetool.service.root.controller.request;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.endpoint.annotation.TechnicalEndpoint;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestDto;
import ust.servicetool.service.root.domain.request.mapper.ServiceRequestMapper;
import ust.servicetool.service.root.domain.request.service.ServiceRequestService;
import ust.servicetool.service.root.service.RootAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.service.root.domain.request.assembler.ServiceRequestDtoAssembler;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/service-requests/internal")
@RequiredArgsConstructor
@TechnicalEndpoint
public class ServiceRequestInternalController {

    private final ServiceRequestService serviceRequestService;
    private final ServiceRequestMapper serviceRequestMapper;
    private final ServiceRequestDtoAssembler serviceRequestDtoAssembler;
    private final RootAccessService accessService;

    @GetMapping("/{id}")
    public ServiceRequestDto getAllById(@PathVariable Long id) {
        var serviceRequest = serviceRequestService.getByIdOrThrow(id);
        return serviceRequestMapper.toDto(serviceRequest);
    }

    @GetMapping
    public List<ServiceRequestDto> getAllById(@RequestParam List<Long> ids) {
        var serviceRequests = serviceRequestService.getAllByIdsOrThrow(ids);
        return serviceRequestDtoAssembler.toDtos(serviceRequests);
    }

    @GetMapping("/{id}/users")
    public ServiceRequestUsersDto getAllUsersRelatedToServiceRequest(@PathVariable Long id) {
        return serviceRequestService.findAllUsersRelatedToServiceRequest(id);
    }

    @GetMapping("/{id}/access")
    public boolean hasAccessToServiceRequest(@PathVariable Long id, @RequestParam Long userId,
                                             @RequestParam Set<Role> roles) {
        return accessService.hasAccessToServiceRequest(id, userId, roles);
    }
}
