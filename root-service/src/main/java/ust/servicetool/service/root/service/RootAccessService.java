package ust.servicetool.service.root.service;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.AccessService;

import java.util.Collection;
import java.util.Set;

public interface RootAccessService extends AccessService {

    boolean hasAccessToCompany(Long companyId);

    boolean hasAccessToRegion(Long regionId);

    boolean hasAccessToLocation(Long locationId);

    boolean hasAccessToUnit(Long unitId);

    boolean hasAccessToUnits(Collection<Long> unitIds);

    boolean hasAccessToUnitDocument(Long unitDocumentId);

    boolean hasAccessToContract(Long contractId);

    boolean hasAccessToServiceRequest(Long serviceRequestId);

    boolean hasAccessToServiceRequest(Long serviceRequestId, Long userId, Set<Role> roles);
}
