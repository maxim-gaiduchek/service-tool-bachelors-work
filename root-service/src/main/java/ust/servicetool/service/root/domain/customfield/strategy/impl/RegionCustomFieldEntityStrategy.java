package ust.servicetool.service.root.domain.customfield.strategy.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.strategy.CustomFieldEntityStrategy;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.service.RegionService;
import ust.servicetool.service.root.service.RootAccessService;

@Component
@RequiredArgsConstructor
public class RegionCustomFieldEntityStrategy implements CustomFieldEntityStrategy {

    private final RegionService regionService;
    private final RootAccessService rootAccessService;

    @Override
    public CustomFieldEntityType getEntityType() {
        return CustomFieldEntityType.REGION;
    }

    @Override
    public Region getByIdOrThrow(Long entityId) {
        return regionService.getByIdOrThrow(entityId);
    }

    @Override
    public boolean canRead(Long entityId) {
        return rootAccessService.hasAccessToRegion(entityId);
    }

    @Override
    public boolean canUpdate(Long entityId) {
        return rootAccessService.hasAnyRole(Role.ROLE_ADMIN) && canRead(entityId);
    }
}
