package ust.servicetool.service.root.domain.general;

import java.util.EnumSet;
import java.util.Set;

public enum ServiceRequestStatusGroup {

    PENDING,
    IN_PROGRESS,
    POSTPONED,
    SUCCESSFUL,
    CANCELED,
    ;

    public static final Set<ServiceRequestStatusGroup> CLOSE_STATUS_GROUPS = EnumSet.of(SUCCESSFUL, CANCELED);
}
