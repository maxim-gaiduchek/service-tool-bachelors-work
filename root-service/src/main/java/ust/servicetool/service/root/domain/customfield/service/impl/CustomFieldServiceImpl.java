package ust.servicetool.service.root.domain.customfield.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomField;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.dto.UpdateCustomFieldsDto;
import ust.servicetool.service.root.domain.customfield.mapper.CustomFieldMapper;
import ust.servicetool.service.root.domain.customfield.repository.CustomFieldRepository;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldAccessService;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldEntityService;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldService;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldUpdateService;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomFieldServiceImpl implements CustomFieldService {

    private final CustomFieldRepository customFieldRepository;
    private final CustomFieldMapper customFieldMapper;
    private final CustomFieldAccessService customFieldAccessService;
    private final CustomFieldEntityService customFieldEntityService;
    private final CustomFieldUpdateService customFieldUpdateService;

    @Override
    @Transactional(readOnly = true)
    public List<CustomFieldDto> findAll(CustomFieldEntityType entityType, Long entityId) {
        customFieldEntityService.getByIdOrThrow(entityType, entityId);
        return toVisibleDtos(findAllByEntity(entityType, entityId));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, List<CustomFieldDto>> findAllByEntityIds(CustomFieldEntityType entityType,
                                                              Collection<Long> entityIds) {
        if (entityIds.isEmpty()) {
            return Map.of();
        }
        return customFieldAccessService.findCurrentRole()
                .map(role -> customFieldRepository
                        .findAllByEntityTypeAndEntityIdInOrderBySortOrderAscIdAsc(entityType, entityIds).stream()
                        .filter(customField -> customFieldAccessService.isVisible(customField, role))
                        .collect(Collectors.groupingBy(CustomField::getEntityId,
                                Collectors.mapping(customField -> toDto(customField, role), Collectors.toList()))))
                .orElseGet(Map::of);
    }

    @Override
    @Transactional
    public List<CustomFieldDto> update(CustomFieldEntityType entityType, Long entityId,
                                       UpdateCustomFieldsDto updateDto) {
        var entity = customFieldEntityService.getByIdOrThrow(entityType, entityId);
        var newCustomFields = customFieldUpdateService.update(entityType, entity, updateDto.getCustomFields());
        return toVisibleDtos(newCustomFields);
    }

    private List<CustomField> findAllByEntity(CustomFieldEntityType entityType, Long entityId) {
        return customFieldRepository.findAllByEntityTypeAndEntityIdOrderBySortOrderAscIdAsc(entityType, entityId);
    }

    private List<CustomFieldDto> toVisibleDtos(List<CustomField> customFields) {
        return customFieldAccessService.findCurrentRole()
                .map(role -> customFields.stream()
                        .filter(customField -> customFieldAccessService.isVisible(customField, role))
                        .map(customField -> toDto(customField, role))
                        .toList())
                .orElseGet(List::of);
    }

    private CustomFieldDto toDto(CustomField customField, Role role) {
        return customFieldAccessService.canSeeVisibleRoles(role)
                ? customFieldMapper.toDto(customField)
                : customFieldMapper.toDtoWithoutVisibleRoles(customField);
    }
}
