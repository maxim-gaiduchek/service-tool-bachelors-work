package ust.servicetool.service.root.controller.general;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeDto;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeSearchRequestDto;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestTypeMapper;
import ust.servicetool.service.root.domain.general.service.ServiceRequestTypeService;
import ust.servicetool.service.root.domain.general.validation.group.ServiceRequestEmergencyGroup;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Service Request Types", description = "Service Request Type management API. Deprecated. To be removed or rewritten")
@RestController
@RequestMapping("/general/service-requests/types")
@RequiredArgsConstructor
public class ServiceRequestTypeController {

    private final ServiceRequestTypeService serviceRequestTypeService;
    private final ServiceRequestTypeMapper serviceRequestTypeMapper;

    @GetMapping("/{id}")
    public ServiceRequestTypeDto get(@PathVariable Long id) {
        var serviceRequestType = serviceRequestTypeService.getByIdOrThrow(id);
        return serviceRequestTypeMapper.toDto(serviceRequestType);
    }

    @GetMapping
    public List<ServiceRequestTypeDto> findAll(@ModelAttribute ServiceRequestTypeSearchRequestDto requestDto) {
        var filter = serviceRequestTypeMapper.requestToFilter(requestDto);
        var serviceRequestTypes = serviceRequestTypeService.findAll(filter);
        return serviceRequestTypeMapper.toDtos(serviceRequestTypes);
    }

    @PostMapping
    @RolesAllowed({"ADMIN"})
    public ServiceRequestTypeDto create(@RequestBody @Validated(CreateGroup.class) ServiceRequestTypeDto serviceRequestTypeDto) {
        var serviceRequestType = serviceRequestTypeService.create(serviceRequestTypeDto);
        return serviceRequestTypeMapper.toDto(serviceRequestType);
    }

    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    public ServiceRequestTypeDto update(@PathVariable Long id,
                                        @RequestBody @Validated(UpdateGroup.class) ServiceRequestTypeDto serviceRequestTypeDto) {
        var serviceRequestType = serviceRequestTypeService.update(id, serviceRequestTypeDto);
        return serviceRequestTypeMapper.toDto(serviceRequestType);
    }

    // TODO create documentation
    @PutMapping("/{id}/emergency")
    @RolesAllowed({"ADMIN"})
    public ServiceRequestTypeDto updateEmergency(@PathVariable Long id,
                                                 @RequestBody @Validated(ServiceRequestEmergencyGroup.class) ServiceRequestTypeDto serviceRequestTypeDto) {
        var serviceRequestType = serviceRequestTypeService.updateEmergencyFlag(id, serviceRequestTypeDto.getEmergencyFlag());
        return serviceRequestTypeMapper.toDto(serviceRequestType);
    }

    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    public void delete(@PathVariable Long id) {
        serviceRequestTypeService.delete(id);
    }
}
