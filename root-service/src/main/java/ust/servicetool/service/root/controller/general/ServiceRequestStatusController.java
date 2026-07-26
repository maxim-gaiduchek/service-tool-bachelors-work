package ust.servicetool.service.root.controller.general;

import ust.servicetool.service.root.controller.general.api.ServiceRequestStatusApi;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusSearchRequestDto;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestStatusMapper;
import ust.servicetool.service.root.domain.general.service.ServiceRequestStatusService;
import ust.servicetool.service.root.domain.general.validation.group.ServiceRequestDefaultGroup;
import ust.servicetool.service.root.domain.general.validation.group.ServiceRequestEmergencyGroup;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ServiceRequestStatusController implements ServiceRequestStatusApi {

    private final ServiceRequestStatusService serviceRequestStatusService;
    private final ServiceRequestStatusMapper serviceRequestStatusMapper;

    @Override
    public ServiceRequestStatusDto get(Long id) {
        var serviceRequestStatus = serviceRequestStatusService.getByIdOrThrow(id);
        return serviceRequestStatusMapper.toDto(serviceRequestStatus);
    }

    @GetMapping
    public List<ServiceRequestStatusDto> findAll(@ModelAttribute ServiceRequestStatusSearchRequestDto requestDto) {
        var filter = serviceRequestStatusMapper.requestToFilter(requestDto);
        var serviceRequestStatuses = serviceRequestStatusService.findAll(filter);
        return serviceRequestStatusMapper.toDtos(serviceRequestStatuses);
    }

    @Override
    public ServiceRequestStatusDto create(ServiceRequestStatusDto serviceRequestStatusDto) {
        var serviceRequestStatus = serviceRequestStatusService.create(serviceRequestStatusDto);
        return serviceRequestStatusMapper.toDto(serviceRequestStatus);
    }

    @Override
    public ServiceRequestStatusDto update(Long id, ServiceRequestStatusDto serviceRequestStatusDto) {
        var serviceRequestStatus = serviceRequestStatusService.update(id, serviceRequestStatusDto);
        return serviceRequestStatusMapper.toDto(serviceRequestStatus);
    }

    // TODO create documentation
    @PutMapping("/{id}/default")
    @RolesAllowed({"ADMIN"})
    public ServiceRequestStatusDto updateDefault(@PathVariable Long id,
                                                 @RequestBody @Validated(ServiceRequestDefaultGroup.class) ServiceRequestStatusDto serviceRequestStatusDto) {
        var serviceRequestStatus = serviceRequestStatusService.updateDefaultFlag(id, serviceRequestStatusDto.getDefaultFlag());
        return serviceRequestStatusMapper.toDto(serviceRequestStatus);
    }

    // TODO create documentation
    @PutMapping("/{id}/emergency")
    @RolesAllowed({"ADMIN"})
    public ServiceRequestStatusDto updateEmergency(@PathVariable Long id,
                                                   @RequestBody @Validated(ServiceRequestEmergencyGroup.class) ServiceRequestStatusDto serviceRequestStatusDto) {
        var serviceRequestStatus = serviceRequestStatusService.updateEmergencyFlag(id, serviceRequestStatusDto.getEmergencyFlag());
        return serviceRequestStatusMapper.toDto(serviceRequestStatus);
    }

    @Override
    public void delete(Long id) {
        serviceRequestStatusService.delete(id);
    }
}
