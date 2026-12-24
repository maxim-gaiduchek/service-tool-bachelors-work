package ust.servicetool.service.root.domain.customfield.strategy.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.service.ContractService;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.strategy.CustomFieldEntityStrategy;
import ust.servicetool.service.root.service.RootAccessService;

@Component
@RequiredArgsConstructor
public class ContractCustomFieldEntityStrategy implements CustomFieldEntityStrategy {

    private final ContractService contractService;
    private final RootAccessService rootAccessService;

    @Override
    public CustomFieldEntityType getEntityType() {
        return CustomFieldEntityType.CONTRACT;
    }

    @Override
    public Contract getByIdOrThrow(Long entityId) {
        return contractService.getByIdOrThrow(entityId);
    }

    @Override
    public boolean canRead(Long entityId) {
        return rootAccessService.hasAccessToContract(entityId);
    }

    @Override
    public boolean canUpdate(Long entityId) {
        return rootAccessService.hasAnyRole(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER) && canRead(entityId);
    }
}
