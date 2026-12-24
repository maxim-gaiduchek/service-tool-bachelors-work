package ust.servicetool.service.root.domain.customfield.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomField;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldAccessService;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.util.Collection;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomFieldAccessServiceImpl implements CustomFieldAccessService {

    private final AuthorizedUserService authorizedUserService;

    @Override
    @Transactional(readOnly = true)
    public Optional<Role> findCurrentRole() {
        return Optional.ofNullable(authorizedUserService.getAuthorizedUser())
                .filter(user -> !Boolean.TRUE.equals(user.getDeleted()))
                .filter(user -> user.getCurrentRole() != null)
                .filter(user -> user.getRoles().contains(user.getCurrentRole()))
                .map(User::getCurrentRole);
    }

    @Override
    public boolean isVisible(CustomField customField, Role role) {
        return isVisible(customField.getVisibleRoles(), role);
    }

    @Override
    public boolean isVisible(Collection<Role> visibleRoles, Role role) {
        return role != null && visibleRoles.contains(role);
    }

    @Override
    public boolean canSeeVisibleRoles(Role role) {
        return role != null && Role.WORKER_ROLES.contains(role);
    }
}
