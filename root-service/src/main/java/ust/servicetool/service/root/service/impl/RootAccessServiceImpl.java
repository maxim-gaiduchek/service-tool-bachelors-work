package ust.servicetool.service.root.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.AccessService;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.service.root.domain.company.service.CompanyService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.service.LocationService;
import ust.servicetool.service.root.domain.location.service.RegionService;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.service.RootAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.Objects;
import java.util.Set;

@Service("accessService")
@RequiredArgsConstructor
public class RootAccessServiceImpl implements RootAccessService {

    private final AccessService commonAccessService;
    private final CompanyService companyService;
    private final UserService userService;
    private final RegionService regionService;
    private final LocationService locationService;
    private final SecurityProvider securityProvider;
    private final UnitService unitService;

    @Override
    public boolean isAuthenticatedUserId(Long userId) {
        return commonAccessService.isAuthenticatedUserId(userId);
    }

    @Override
    public boolean isAuthenticatedUserId(Long userId, Principal principal) {
        return commonAccessService.isAuthenticatedUserId(userId, principal);
    }

    @Override
    public boolean isAdmin() {
        return commonAccessService.isAdmin();
    }

    @Override
    public boolean isWorker() {
        return commonAccessService.isWorker();
    }

    @Override
    public boolean isServiceManager() {
        return commonAccessService.isServiceManager();
    }

    @Override
    public boolean isServiceCoordinator() {
        return commonAccessService.isServiceCoordinator();
    }

    @Override
    public boolean isContactPerson() {
        return commonAccessService.isContactPerson();
    }

    @Override
    public boolean hasAnyRole(Role... roles) {
        return commonAccessService.hasAnyRole(roles);
    }

    @Override
    public boolean hasAnyRole(Set<Role> userRoles, Role... roles) {
        return commonAccessService.hasAnyRole(userRoles, roles);
    }

    @Override
    public boolean hasAccessToCompany(Long companyId) {
        if (isWorker()) {
            return true;
        }
        var company = companyService.getByIdOrThrow(companyId);
        var user = fetchUser();
        if (!(user instanceof ContactPerson contactPerson)) {
            return false;
        }
        return Objects.equals(company.getId(), contactPerson.getCompany().getId());
    }

    @Override
    public boolean hasAccessToRegion(Long regionId) {
        if (isAdmin()) {
            return true;
        }
        var region = regionService.getByIdOrThrow(regionId);
        var user = fetchUser();
        return hasAccessToRegion(region, user);
    }

    @Override
    public boolean hasAccessToLocation(Long locationId) {
        if (isAdmin()) {
            return true;
        }
        var location = locationService.getByIdOrThrow(locationId);
        var user = fetchUser();
        return hasAccessToLocation(location, user);
    }

    @Override
    public boolean hasAccessToUnit(Long unitId) {
        if (isAdmin()) {
            return true;
        }
        var unit = unitService.getByIdOrThrow(unitId);
        var user = fetchUser();
        return hasAccessToLocation(unit.getLocation(), user);
    }

    private boolean hasAccessToRegion(Region region, User user) {
        if (isAdmin()) {
            return true;
        }
        if (user instanceof Worker worker) {
            return worker.getRegions().stream()
                    .anyMatch(workerRegion -> Objects.equals(workerRegion.getId(), region.getId()));
        }
        if (user instanceof ContactPerson contactPerson) {
            return contactPerson.getLocations().stream()
                    .map(Location::getRegion)
                    .anyMatch(contactPersonRegion -> Objects.equals(contactPersonRegion.getId(), region.getId()));
        }
        return false;
    }

    private boolean hasAccessToLocation(Location location, User user) {
        if (isAdmin()) {
            return true;
        }
        if (user instanceof Worker worker) {
            return worker.getRegions().stream()
                    .anyMatch(workerRegion -> Objects.equals(workerRegion.getId(), location.getRegion().getId()));
        }
        if (user instanceof ContactPerson contactPerson) {
            return contactPerson.getLocations().stream()
                    .anyMatch(contactPersonLocation -> Objects.equals(contactPersonLocation.getId(), location.getId()));
        }
        return false;
    }

    private User fetchUser() {
        var userId = securityProvider.fetchUserId();
        return userService.getByIdOrThrow(userId);
    }
}
