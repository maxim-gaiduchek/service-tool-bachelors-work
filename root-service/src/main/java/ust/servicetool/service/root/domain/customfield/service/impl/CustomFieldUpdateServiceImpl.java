package ust.servicetool.service.root.domain.customfield.service.impl;

import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.customfield.CustomField;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldsHistoryDto;
import ust.servicetool.service.root.domain.customfield.exception.code.CustomFieldExceptionCode;
import ust.servicetool.service.root.domain.customfield.mapper.CustomFieldMapper;
import ust.servicetool.service.root.domain.customfield.repository.CustomFieldRepository;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldAccessService;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldUpdateService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class CustomFieldUpdateServiceImpl implements CustomFieldUpdateService {

    private static final String LOCK_KEY_FORMAT = "custom_field:%s:%d";

    private final CustomFieldRepository customFieldRepository;
    private final CustomFieldMapper customFieldMapper;
    private final CustomFieldAccessService customFieldAccessService;
    private final HistoryService historyService;
    private final ErrorParamMapper errorParamMapper;

    @Override
    @Transactional
    public List<CustomField> update(CustomFieldEntityType entityType, BaseEntity entity,
                                    List<CustomFieldDto> customFieldDtos) {
        var entityId = entity.getId();
        var role = getCurrentRoleOrThrow();

        customFieldRepository.lock(LOCK_KEY_FORMAT.formatted(entityType, entityId));
        var oldCustomFields = customFieldRepository
                .findAllByEntityTypeAndEntityIdOrderBySortOrderAscIdAsc(entityType, entityId);
        var oldHistoryDto = customFieldMapper.toHistoryDto(entityId, oldCustomFields);

        var newCustomFields = update(oldCustomFields, customFieldDtos, role, () -> CustomField.builder()
                .entityType(entityType)
                .entityId(entityId)
                .build());
        createHistory(oldHistoryDto, newCustomFields, entityType, entity);

        return newCustomFields;
    }

    @Override
    @Transactional
    public void updateIfSpecified(CustomFieldEntityType entityType, BaseEntity entity,
                                  List<CustomFieldDto> customFieldDtos) {
        if (customFieldDtos != null) {
            update(entityType, entity, customFieldDtos);
        }
    }

    private List<CustomField> update(List<CustomField> customFields, List<CustomFieldDto> customFieldDtos, Role role,
                                     Supplier<CustomField> customFieldSupplier) {
        var visibleCustomFieldsById = customFields.stream()
                .filter(customField -> customFieldAccessService.isVisible(customField, role))
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        checkIds(customFieldDtos, visibleCustomFieldsById.keySet());
        checkVisibleToCurrentRole(customFieldDtos, role);

        var updatedIds = extractIds(customFieldDtos);
        var sortOrders = buildSortOrders(customFields, updatedIds, customFieldDtos.size() - updatedIds.size());
        var updatedCustomFields = IntStream.range(0, customFieldDtos.size())
                .mapToObj(i -> {
                    var dto = customFieldDtos.get(i);
                    var customField = dto.getId() == null
                            ? customFieldSupplier.get()
                            : visibleCustomFieldsById.get(dto.getId());
                    updateFields(customField, dto, resolveVisibleRoles(dto, role), sortOrders.get(i));
                    return customField;
                })
                .toList();
        var deletedCustomFields = visibleCustomFieldsById.values().stream()
                .filter(customField -> !updatedIds.contains(customField.getId()))
                .toList();
        var hiddenCustomFields = customFields.stream()
                .filter(customField -> !visibleCustomFieldsById.containsKey(customField.getId()))
                .toList();

        customFieldRepository.deleteAll(deletedCustomFields);
        var savedCustomFields = customFieldRepository.saveAll(updatedCustomFields);

        return Stream.concat(hiddenCustomFields.stream(), savedCustomFields.stream())
                .sorted(Comparator.comparing(CustomField::getSortOrder).thenComparing(BaseEntity::getId))
                .toList();
    }

    private Set<Long> extractIds(List<CustomFieldDto> customFieldDtos) {
        return customFieldDtos.stream()
                .map(CustomFieldDto::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private List<Integer> buildSortOrders(List<CustomField> customFields, Set<Long> updatedIds,
                                          int newCustomFieldsCount) {
        var usedSortOrders = customFields.stream()
                .filter(customField -> updatedIds.contains(customField.getId()))
                .map(CustomField::getSortOrder);
        var nextSortOrder = customFields.stream()
                .mapToInt(CustomField::getSortOrder)
                .max()
                .orElse(-1) + 1;
        var newSortOrders = Stream.iterate(nextSortOrder, sortOrder -> sortOrder + 1)
                .limit(newCustomFieldsCount);
        return Stream.concat(usedSortOrders, newSortOrders)
                .toList();
    }

    private Set<Role> resolveVisibleRoles(CustomFieldDto customFieldDto, Role role) {
        return customFieldAccessService.canSeeVisibleRoles(role)
                ? customFieldDto.getVisibleRoles()
                : EnumSet.allOf(Role.class);
    }

    private void updateFields(CustomField customField, CustomFieldDto customFieldDto, Set<Role> visibleRoles,
                              Integer sortOrder) {
        customField.setKey(customFieldDto.getKey().trim());
        customField.setValue(customFieldDto.getValue().trim());
        customField.setSortOrder(sortOrder);
        if (!customField.getVisibleRoles().equals(visibleRoles)) {
            customField.getVisibleRoles().clear();
            customField.getVisibleRoles().addAll(visibleRoles);
        }
    }

    private void checkIds(List<CustomFieldDto> customFieldDtos, Set<Long> visibleIds) {
        var checkedIds = new HashSet<Long>();
        customFieldDtos.stream()
                .map(CustomFieldDto::getId)
                .filter(Objects::nonNull)
                .forEach(id -> {
                    if (!checkedIds.add(id)) {
                        throw new ValidationException(CustomFieldExceptionCode.CUSTOM_FIELD_IS_SPECIFIED_MORE_THAN_ONCE,
                                errorParamMapper.mapToParamDto(id));
                    }
                    if (!visibleIds.contains(id)) {
                        throw new EntityNotFoundException(CustomFieldExceptionCode.CUSTOM_FIELD_DOES_NOT_EXIST,
                                errorParamMapper.mapToParamDto(id));
                    }
                });
    }

    private void checkVisibleToCurrentRole(List<CustomFieldDto> customFieldDtos, Role role) {
        var allVisible = customFieldDtos.stream()
                .allMatch(customFieldDto -> customFieldAccessService.isVisible(customFieldDto.getVisibleRoles(), role));
        if (!allVisible) {
            throw new ValidationException(CustomFieldExceptionCode.CUSTOM_FIELD_MUST_BE_VISIBLE_TO_CURRENT_ROLE,
                    errorParamMapper.mapToParamDto(role));
        }
    }

    private Role getCurrentRoleOrThrow() {
        return customFieldAccessService.findCurrentRole()
                .orElseThrow(() -> new AccessException(
                        CustomFieldExceptionCode.CUSTOM_FIELDS_CANNOT_BE_CHANGED_WITHOUT_CURRENT_ROLE));
    }

    private void createHistory(CustomFieldsHistoryDto oldHistoryDto, List<CustomField> newCustomFields,
                               CustomFieldEntityType entityType, BaseEntity entity) {
        findHistoryEntityType(entityType, entity).ifPresent(historyEntityType -> {
            var newHistoryDto = customFieldMapper.toHistoryDto(entity.getId(), newCustomFields);
            historyService.createHistoryForUpdatedEntity(oldHistoryDto, newHistoryDto, entity.getId(),
                    historyEntityType, HistoryAction.UPDATE_CUSTOM_FIELDS);
        });
    }

    private Optional<HistoryEntityType> findHistoryEntityType(CustomFieldEntityType entityType, BaseEntity entity) {
        var unproxiedEntity = Hibernate.unproxy(entity);
        return switch (entityType) {
            case COMPANY -> Optional.of(HistoryEntityType.COMPANY);
            case CONTRACT -> Optional.of(HistoryEntityType.CONTRACT);
            case REGION -> Optional.of(HistoryEntityType.REGION);
            case LOCATION -> Optional.of(HistoryEntityType.LOCATION);
            case SERVICE_REQUEST -> Optional.of(HistoryEntityType.SERVICE_REQUEST);
            case UNIT -> switch (unproxiedEntity) {
                case Truck ignored -> Optional.of(HistoryEntityType.TRUCK);
                case Attachment ignored -> Optional.of(HistoryEntityType.ATTACHMENT);
                default -> Optional.empty();
            };
            case USER -> switch (unproxiedEntity) {
                case Worker ignored -> Optional.of(HistoryEntityType.WORKER);
                case ContactPerson ignored -> Optional.of(HistoryEntityType.CONTACT_PERSON);
                default -> Optional.empty();
            };
        };
    }
}
