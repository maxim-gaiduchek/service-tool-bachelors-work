package ust.servicetool.service.root.domain.history.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.dto.HistorySearchRequestDto;
import ust.servicetool.service.root.domain.history.service.HistoryAccessService;
import ust.servicetool.service.root.service.RootAccessService;

import java.util.List;
import java.util.function.Predicate;

@Service("historyAccessService")
@RequiredArgsConstructor
public class HistoryAccessServiceImpl implements HistoryAccessService {

    private final RootAccessService rootAccessService;

    @Override
    @Transactional(readOnly = true)
    public boolean canRead(HistorySearchRequestDto requestDto) {
        if (rootAccessService.hasAnyRole(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER)) {
            return true;
        }
        var entityIds = requestDto.getEntityIds();
        var entityTypes = requestDto.getEntityTypes();
        if (CollectionUtils.isEmpty(entityIds) || CollectionUtils.size(entityTypes) != 1) {
            return false;
        }
        var entityType = entityTypes.getFirst();
        if (rootAccessService.isWorker()) {
            return canWorkerRead(entityType, entityIds);
        }
        if (rootAccessService.isContactPerson()) {
            return entityType == HistoryEntityType.SERVICE_REQUEST
                   && allMatch(entityIds, rootAccessService::hasAccessToServiceRequest);
        }
        return false;
    }

    private boolean canWorkerRead(HistoryEntityType entityType, List<Long> entityIds) {
        return switch (entityType) {
            case TRUCK, ATTACHMENT -> allMatch(entityIds, rootAccessService::hasAccessToUnit);
            case CONTRACT -> allMatch(entityIds, rootAccessService::hasAccessToContract);
            case SERVICE_REQUEST -> allMatch(entityIds, rootAccessService::hasAccessToServiceRequest);
            case COMPANY -> allMatch(entityIds, rootAccessService::hasAccessToCompany);
            case LOCATION -> allMatch(entityIds, rootAccessService::hasAccessToLocation);
            case REGION -> allMatch(entityIds, rootAccessService::hasAccessToRegion);
            case WORKER, CONTACT_PERSON, UNIT_DOCUMENT -> false;
        };
    }

    private boolean allMatch(List<Long> entityIds, Predicate<Long> hasAccess) {
        return entityIds.stream().allMatch(hasAccess);
    }
}
