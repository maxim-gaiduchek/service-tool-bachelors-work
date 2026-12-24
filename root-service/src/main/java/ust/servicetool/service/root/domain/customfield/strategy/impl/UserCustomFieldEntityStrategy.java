package ust.servicetool.service.root.domain.customfield.strategy.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.strategy.CustomFieldEntityStrategy;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.service.RootAccessService;

@Component
@RequiredArgsConstructor
public class UserCustomFieldEntityStrategy implements CustomFieldEntityStrategy {

    private final UserService userService;
    private final RootAccessService rootAccessService;

    @Override
    public CustomFieldEntityType getEntityType() {
        return CustomFieldEntityType.USER;
    }

    @Override
    public User getByIdOrThrow(Long entityId) {
        return userService.getByIdOrThrow(entityId);
    }

    @Override
    public boolean canRead(Long entityId) {
        return rootAccessService.isWorker() || rootAccessService.isAuthenticatedUserId(entityId);
    }

    @Override
    public boolean canUpdate(Long entityId) {
        return rootAccessService.hasAnyRole(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER) && canRead(entityId);
    }
}
