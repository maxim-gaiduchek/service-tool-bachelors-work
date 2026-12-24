package ust.servicetool.service.root.domain.customfield.service;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;

public interface CustomFieldEntityService {

    BaseEntity getByIdOrThrow(CustomFieldEntityType entityType, Long entityId);

    boolean canRead(CustomFieldEntityType entityType, Long entityId);

    boolean canUpdate(CustomFieldEntityType entityType, Long entityId);
}
