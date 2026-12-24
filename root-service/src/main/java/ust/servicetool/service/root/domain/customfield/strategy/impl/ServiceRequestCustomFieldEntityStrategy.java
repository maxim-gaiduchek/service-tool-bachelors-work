package ust.servicetool.service.root.domain.customfield.strategy.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.strategy.CustomFieldEntityStrategy;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.service.ServiceRequestService;
import ust.servicetool.service.root.service.RootAccessService;

@Component
@RequiredArgsConstructor
public class ServiceRequestCustomFieldEntityStrategy implements CustomFieldEntityStrategy {

    private final ServiceRequestService serviceRequestService;
    private final RootAccessService rootAccessService;

    @Override
    public CustomFieldEntityType getEntityType() {
        return CustomFieldEntityType.SERVICE_REQUEST;
    }

    @Override
    public ServiceRequest getByIdOrThrow(Long entityId) {
        return serviceRequestService.getByIdOrThrow(entityId);
    }

    @Override
    public boolean canRead(Long entityId) {
        return rootAccessService.hasAccessToServiceRequest(entityId);
    }

    @Override
    public boolean canUpdate(Long entityId) {
        return rootAccessService.hasAnyRole(Role.ROLE_ADMIN, Role.ROLE_SERVICE_COORDINATOR) && canRead(entityId);
    }
}
