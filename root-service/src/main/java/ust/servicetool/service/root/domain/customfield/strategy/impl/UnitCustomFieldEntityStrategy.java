package ust.servicetool.service.root.domain.customfield.strategy.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.strategy.CustomFieldEntityStrategy;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.service.RootAccessService;

@Component
@RequiredArgsConstructor
public class UnitCustomFieldEntityStrategy implements CustomFieldEntityStrategy {

    private final UnitService unitService;
    private final RootAccessService rootAccessService;

    @Override
    public CustomFieldEntityType getEntityType() {
        return CustomFieldEntityType.UNIT;
    }

    @Override
    public Unit getByIdOrThrow(Long entityId) {
        return unitService.getByIdOrThrow(entityId);
    }

    @Override
    public boolean canRead(Long entityId) {
        return rootAccessService.hasAccessToUnit(entityId);
    }

    @Override
    public boolean canUpdate(Long entityId) {
        return rootAccessService.hasAnyRole(Role.ROLE_ADMIN, Role.ROLE_SERVICE_COORDINATOR) && canRead(entityId);
    }
}
