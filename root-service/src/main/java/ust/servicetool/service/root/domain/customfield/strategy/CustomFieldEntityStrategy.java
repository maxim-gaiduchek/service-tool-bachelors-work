package ust.servicetool.service.root.domain.customfield.strategy;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;

public interface CustomFieldEntityStrategy {

    CustomFieldEntityType getEntityType();

    BaseEntity getByIdOrThrow(Long entityId);

    boolean canRead(Long entityId);

    boolean canUpdate(Long entityId);
}
