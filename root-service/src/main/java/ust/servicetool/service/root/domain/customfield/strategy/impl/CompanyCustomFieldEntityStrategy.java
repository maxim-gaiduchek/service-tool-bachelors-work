package ust.servicetool.service.root.domain.customfield.strategy.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.service.CompanyService;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.strategy.CustomFieldEntityStrategy;
import ust.servicetool.service.root.service.RootAccessService;

@Component
@RequiredArgsConstructor
public class CompanyCustomFieldEntityStrategy implements CustomFieldEntityStrategy {

    private final CompanyService companyService;
    private final RootAccessService rootAccessService;

    @Override
    public CustomFieldEntityType getEntityType() {
        return CustomFieldEntityType.COMPANY;
    }

    @Override
    public Company getByIdOrThrow(Long entityId) {
        return companyService.getByIdOrThrow(entityId);
    }

    @Override
    public boolean canRead(Long entityId) {
        return rootAccessService.hasAccessToCompany(entityId);
    }

    @Override
    public boolean canUpdate(Long entityId) {
        return rootAccessService.hasAnyRole(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER) && canRead(entityId);
    }
}
