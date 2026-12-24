package ust.servicetool.service.root.domain.customfield.service;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomField;

import java.util.Collection;
import java.util.Optional;

public interface CustomFieldAccessService {

    Optional<Role> findCurrentRole();

    boolean isVisible(CustomField customField, Role role);

    boolean isVisible(Collection<Role> visibleRoles, Role role);

    boolean canSeeVisibleRoles(Role role);
}
