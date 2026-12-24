package ust.servicetool.service.root.domain.customfield.strategy.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.strategy.CustomFieldEntityStrategy;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.service.LocationService;
import ust.servicetool.service.root.service.RootAccessService;

@Component
@RequiredArgsConstructor
public class LocationCustomFieldEntityStrategy implements CustomFieldEntityStrategy {

    private final LocationService locationService;
    private final RootAccessService rootAccessService;

    @Override
    public CustomFieldEntityType getEntityType() {
        return CustomFieldEntityType.LOCATION;
    }

    @Override
    public Location getByIdOrThrow(Long entityId) {
        return locationService.getByIdOrThrow(entityId);
    }

    @Override
    public boolean canRead(Long entityId) {
        return rootAccessService.hasAccessToLocation(entityId);
    }

    @Override
    public boolean canUpdate(Long entityId) {
        return rootAccessService.hasAnyRole(Role.ROLE_ADMIN) && canRead(entityId);
    }
}
