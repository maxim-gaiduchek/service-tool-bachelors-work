package ust.servicetool.service.root.domain.customfield.service;

import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.dto.UpdateCustomFieldsDto;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CustomFieldService {

    List<CustomFieldDto> findAll(CustomFieldEntityType entityType, Long entityId);

    Map<Long, List<CustomFieldDto>> findAllByEntityIds(CustomFieldEntityType entityType, Collection<Long> entityIds);

    List<CustomFieldDto> update(CustomFieldEntityType entityType, Long entityId, UpdateCustomFieldsDto updateDto);
}
