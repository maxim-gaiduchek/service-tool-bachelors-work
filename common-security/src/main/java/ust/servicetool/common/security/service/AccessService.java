package ust.servicetool.common.security.service;

import ust.servicetool.common.security.domain.Role;

import java.security.Principal;
import java.util.Set;

public interface AccessService {

    boolean isAuthenticatedUserId(Long userId);

    boolean isAuthenticatedUserId(Long userId, Principal principal);

    boolean isAdmin();

    boolean isWorker();

    boolean isServiceManager();

    boolean isServiceCoordinator();

    boolean isContactPerson();

    boolean hasAnyRole(Role... roles);

    boolean hasAnyRole(Set<Role> userRoles, Role... roles);
}
