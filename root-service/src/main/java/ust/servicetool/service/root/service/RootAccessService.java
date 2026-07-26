package ust.servicetool.service.root.service;

import ust.servicetool.common.security.service.AccessService;

public interface RootAccessService extends AccessService {

    boolean hasAccessToCompany(Long companyId);

    boolean hasAccessToRegion(Long regionId);

    boolean hasAccessToLocation(Long locationId);

    boolean hasAccessToUnit(Long unitId);
}
