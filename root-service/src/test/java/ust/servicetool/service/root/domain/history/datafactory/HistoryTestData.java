package ust.servicetool.service.root.domain.history.datafactory;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import ust.servicetool.service.root.domain.user.User;

import java.util.HashSet;
import java.util.Set;

public final class HistoryTestData {

    private HistoryTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static History createTestHistory(HistoryEntityType entityType, Long entityId,
                                            HistoryEntityType linkedEntityType, Long linkedEntityId,
                                            User createdByUser, HistoryOperationType operationType,
                                            HistoryAction action) {
        return History.builder()
                .entityType(entityType)
                .entityId(entityId)
                .linkedEntityType(linkedEntityType)
                .linkedEntityId(linkedEntityId)
                .createdByUser(createdByUser)
                .operationType(operationType)
                .action(action)
                .restricted(false)
                .visibleRoles(new HashSet<>())
                .build();
    }

    public static History createTestRestrictedHistory(HistoryEntityType entityType, Long entityId,
                                                      User createdByUser, HistoryOperationType operationType,
                                                      HistoryAction action, Set<Role> visibleRoles) {
        var history = createTestHistory(entityType, entityId, null, null, createdByUser, operationType, action);
        history.setRestricted(true);
        history.setVisibleRoles(new HashSet<>(visibleRoles));
        return history;
    }
}
