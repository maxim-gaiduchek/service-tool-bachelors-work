package ust.servicetool.common.security.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.AccessService;
import ust.servicetool.common.security.service.SecurityProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;

@Service("commonAccessService")
@RequiredArgsConstructor
public class AccessServiceImpl implements AccessService {

    private final SecurityProvider securityProvider;

    @Override
    public boolean isAuthenticatedUserId(Long userId) {
        return Objects.equals(securityProvider.fetchUserId(), userId);
    }

    @Override
    public boolean isAuthenticatedUserId(Long userId, Principal principal) {
        return Objects.equals(securityProvider.fetchUserId(principal), userId);
    }

    @Override
    public boolean isAdmin() {
        return hasAnyRole(Role.ROLE_ADMIN);
    }

    @Override
    public boolean isWorker() {
        return hasAnyRole(Role.WORKER_ROLES.toArray(Role[]::new));
    }

    @Override
    public boolean isServiceManager() {
        return hasAnyRole(Role.ROLE_SERVICE_MANAGER);
    }

    @Override
    public boolean isServiceCoordinator() {
        return hasAnyRole(Role.ROLE_SERVICE_COORDINATOR);
    }

    @Override
    public boolean isContactPerson() {
        return hasAnyRole(Role.ROLE_COMPANY_CONTACT_PERSON);
    }

    @Override
    public boolean hasAnyRole(Role... roles) {
        var userRoles = securityProvider.fetchUserAuth().getRoles();
        return hasAnyRole(userRoles, roles);
    }

    @Override
    public boolean hasAnyRole(Set<Role> userRoles, Role... roles) {
        if (roles == null) {
            return false;
        }
        return Arrays.stream(roles).anyMatch(userRoles::contains);
    }
}
