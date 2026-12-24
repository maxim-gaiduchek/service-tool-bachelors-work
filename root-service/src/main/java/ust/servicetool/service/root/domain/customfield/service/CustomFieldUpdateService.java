package ust.servicetool.service.root.domain.customfield.service;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.customfield.CustomField;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;

import java.util.List;

public interface CustomFieldUpdateService {

    List<CustomField> update(CustomFieldEntityType entityType, BaseEntity entity, List<CustomFieldDto> customFieldDtos);

    void updateIfSpecified(CustomFieldEntityType entityType, BaseEntity entity, List<CustomFieldDto> customFieldDtos);
}
