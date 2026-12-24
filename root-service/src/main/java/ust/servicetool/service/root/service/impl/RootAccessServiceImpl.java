package ust.servicetool.service.root.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.AccessService;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.service.root.domain.company.service.CompanyService;
import ust.servicetool.service.root.domain.contract.service.ContractService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.service.LocationService;
import ust.servicetool.service.root.domain.location.service.RegionService;
import ust.servicetool.service.root.domain.request.service.ServiceRequestService;
import ust.servicetool.service.root.domain.unit.service.UnitDocumentService;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.service.RootAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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
    private final UnitDocumentService unitDocumentService;
    private final ContractService contractService;
    private final ServiceRequestService serviceRequestService;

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
        if (hasUnrestrictedAccess()) {
            return true;
        }
        var company = companyService.getByIdOrThrow(companyId);
        var user = fetchUser();
        if (user instanceof Worker worker) {
            var regionIds = worker.getRegions().stream()
                    .map(Region::getId)
                    .collect(Collectors.toSet());
            return locationService.existsByCompanyIdAndRegionIds(company.getId(), regionIds);
        }
        if (user instanceof ContactPerson contactPerson) {
            return Objects.equals(company.getId(), contactPerson.getCompany().getId());
        }
        return false;
    }

    @Override
    public boolean hasAccessToRegion(Long regionId) {
        if (hasUnrestrictedAccess()) {
            return true;
        }
        var region = regionService.getByIdOrThrow(regionId);
        var user = fetchUser();
        return hasAccessToRegion(region, user);
    }

    @Override
    public boolean hasAccessToLocation(Long locationId) {
        if (hasUnrestrictedAccess()) {
            return true;
        }
        var location = locationService.getByIdOrThrow(locationId);
        var user = fetchUser();
        return hasAccessToLocation(location, user);
    }

    @Override
    public boolean hasAccessToUnit(Long unitId) {
        if (hasUnrestrictedAccess()) {
            return true;
        }
        var unit = unitService.getByIdOrThrow(unitId);
        var user = fetchUser();
        return hasAccessToLocation(unit.getLocation(), user);
    }

    @Override
    public boolean hasAccessToUnits(Collection<Long> unitIds) {
        if (hasUnrestrictedAccess()) {
            return true;
        }
        var units = unitService.getAllByIdsOrThrow(unitIds);
        var user = fetchUser();
        return units.stream()
                .allMatch(unit -> hasAccessToLocation(unit.getLocation(), user));
    }

    @Override
    public boolean hasAccessToUnitDocument(Long unitDocumentId) {
        if (hasUnrestrictedAccess()) {
            return true;
        }
        var unit = unitDocumentService.getByIdOrThrow(unitDocumentId).getUnit();
        return hasAccessToLocation(unit.getLocation(), fetchUser());
    }

    @Override
    public boolean hasAccessToContract(Long contractId) {
        if (hasUnrestrictedAccess()) {
            return true;
        }
        var companyId = contractService.getByIdOrThrow(contractId).getCompany().getId();
        var user = fetchUser();
        if (user instanceof Worker worker) {
            var regionIds = worker.getRegions().stream()
                    .map(Region::getId)
                    .collect(Collectors.toSet());
            return locationService.existsByCompanyIdAndRegionIds(companyId, regionIds);
        }
        if (user instanceof ContactPerson contactPerson) {
            return contactPerson.getLocations().stream()
                    .anyMatch(location -> Objects.equals(location.getCompany().getId(), companyId));
        }
        return false;
    }

    @Override
    public boolean hasAccessToServiceRequest(Long serviceRequestId) {
        if (hasUnrestrictedAccess()) {
            return true;
        }
        var serviceRequest = serviceRequestService.getByIdOrThrow(serviceRequestId);
        var user = fetchUser();
        return serviceRequest.getUnits().stream()
                .anyMatch(unit -> hasAccessToLocation(unit.getLocation(), user));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAccessToServiceRequest(Long serviceRequestId, Long userId, Set<Role> roles) {
        if (hasAnyRole(roles, Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER)) {
            return true;
        }
        var serviceRequest = serviceRequestService.getByIdOrThrow(serviceRequestId);
        var user = userService.getByIdOrThrow(userId);
        return serviceRequest.getUnits().stream()
                .anyMatch(unit -> isLocationInUserScope(unit.getLocation(), user));
    }

    private boolean hasUnrestrictedAccess() {
        return hasAnyRole(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER);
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
        return isAdmin() || isLocationInUserScope(location, user);
    }

    private boolean isLocationInUserScope(Location location, User user) {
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
