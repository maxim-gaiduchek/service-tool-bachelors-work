package ust.servicetool.service.root.domain.history.service.impl;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldAccessService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryChangeItem;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.history.dto.HistoryDto;
import ust.servicetool.service.root.domain.history.dto.HistorySearchResultDto;
import ust.servicetool.service.root.domain.history.exception.HistoryException;
import ust.servicetool.service.root.domain.history.exception.code.HistoryExceptionCode;
import ust.servicetool.service.root.domain.history.filter.HistoryFilter;
import ust.servicetool.service.root.domain.history.mapper.HistoryMapper;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.history.service.HistoryVisibilityService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class HistoryServiceImpl implements HistoryService {

    private final HistoryRepository historyRepository;
    private final HistoryMapper historyMapper;
    private final ErrorParamMapper errorParamMapper;
    private final ObjectMapper objectMapper;
    private final AuthorizedUserService authorizedUserService;
    private final HistoryVisibilityService historyVisibilityService;
    private final CustomFieldAccessService customFieldAccessService;
    private final ContractRepository contractRepository;

    @Override
    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<History> findById(Long id) {
        return historyRepository.findById(id);
    }

    @Override
    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public History getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(HistoryExceptionCode.HISTORY_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public HistorySearchResultDto findAll(HistoryFilter filter) {
        var role = customFieldAccessService.findCurrentRole().orElse(null);
        var specification = filter.buildSpecificationWithSort(role);
        var pageable = filter.buildPageable();
        var page = historyRepository.findAll(specification, pageable);
        var searchResultDto = historyMapper.toSearchResultDto(page, pageable.getPageNumber() + 1,
                page.getTotalPages(), page.getTotalElements());
        searchResultDto.getHistories().forEach(historyDto -> historyDto.setChanges(
                historyVisibilityService.filterChanges(historyDto.getAction(), historyDto.getChanges(), role)));
        enrichWithLinkedContractNumbers(searchResultDto.getHistories());
        return searchResultDto;
    }

    private void enrichWithLinkedContractNumbers(List<HistoryDto> histories) {
        var linkedContractHistories = histories.stream()
                .filter(historyDto -> HistoryEntityType.CONTRACT == historyDto.getLinkedEntityType())
                .toList();
        var contractIds = linkedContractHistories.stream()
                .map(HistoryDto::getLinkedEntityId)
                .collect(Collectors.toSet());
        if (contractIds.isEmpty()) {
            return;
        }
        var contractNumbers = contractRepository.findAllById(contractIds).stream()
                .collect(Collectors.toMap(BaseEntity::getId, Contract::getContractNumber));
        linkedContractHistories.forEach(historyDto -> historyDto.setLinkedContractNumber(
                contractNumbers.get(historyDto.getLinkedEntityId())));
    }

    @Override
    public <T extends BaseEntityHistoryDto> History createHistoryForNewEntity(T newEntity, Long entityId,
                                                                              HistoryEntityType entityType,
                                                                              HistoryAction action) {
        return createHistory(null, newEntity, entityId, entityType, null, null,
                HistoryOperationType.CREATE, action);
    }

    @Override
    public <T extends BaseEntityHistoryDto> History createHistoryForNewLinkedEntity(T newEntity, Long entityId,
                                                                                    HistoryEntityType entityType,
                                                                                    Long linkedEntityId,
                                                                                    HistoryEntityType linkedEntityType,
                                                                                    HistoryAction action) {
        return createHistory(null, newEntity, entityId, entityType, linkedEntityId, linkedEntityType,
                HistoryOperationType.CREATE_LINKED_ENTITY, action);
    }

    @Override
    public <T extends BaseEntityHistoryDto> History createHistoryForUpdatedEntity(T oldEntity, T newEntity,
                                                                                  Long entityId,
                                                                                  HistoryEntityType entityType,
                                                                                  HistoryAction action) {
        return createHistory(oldEntity, newEntity, entityId, entityType, null, null,
                HistoryOperationType.UPDATE, action);
    }

    @Override
    public <T extends BaseEntityHistoryDto> History createHistoryForUpdatedLinkedEntity(T oldEntity, T newEntity,
                                                                                        Long entityId,
                                                                                        HistoryEntityType entityType,
                                                                                        Long linkedEntityId,
                                                                                        HistoryEntityType linkedEntityType,
                                                                                        HistoryAction action) {
        return createHistory(oldEntity, newEntity, entityId, entityType, linkedEntityId, linkedEntityType,
                HistoryOperationType.UPDATE_LINKED_ENTITY, action);
    }

    @Override
    public <T extends BaseEntityHistoryDto> History createHistoryForDeletedEntity(T oldEntity, T newEntity,
                                                                                  Long entityId,
                                                                                  HistoryEntityType entityType,
                                                                                  HistoryAction action) {
        return createHistory(oldEntity, newEntity, entityId, entityType, null, null,
                HistoryOperationType.DELETE, action);
    }

    @Override
    public <T extends BaseEntityHistoryDto> History createHistoryForDeletedLinkedEntity(T oldEntity, T newEntity,
                                                                                        Long entityId,
                                                                                        HistoryEntityType entityType,
                                                                                        Long linkedEntityId,
                                                                                        HistoryEntityType linkedEntityType,
                                                                                        HistoryAction action) {
        return createHistory(oldEntity, newEntity, entityId, entityType, linkedEntityId, linkedEntityType,
                HistoryOperationType.DELETE_LINKED_ENTITY, action);
    }

    @Override
    public <T extends BaseEntityHistoryDto> History createHistoryForDeletedEntity(T oldEntity, Long entityId,
                                                                                  HistoryEntityType entityType,
                                                                                  HistoryAction action) {
        return createHistory(oldEntity, null, entityId, entityType, null, null,
                HistoryOperationType.DELETE, action);
    }

    @Override
    public <T extends BaseEntityHistoryDto> History createHistoryForDeletedLinkedEntity(T oldEntity, Long entityId,
                                                                                        HistoryEntityType entityType,
                                                                                        Long linkedEntityId,
                                                                                        HistoryEntityType linkedEntityType,
                                                                                        HistoryAction action) {
        return createHistory(oldEntity, null, entityId, entityType, linkedEntityId, linkedEntityType,
                HistoryOperationType.DELETE_LINKED_ENTITY, action);
    }

    @Override
    public <T extends BaseEntityHistoryDto> History createHistory(T oldEntity, T newEntity,
                                                                  Long entityId, HistoryEntityType entityType,
                                                                  Long linkedEntityId, HistoryEntityType linkedEntityType,
                                                                  HistoryOperationType operationType,
                                                                  HistoryAction action) {
        var changes = generateChanges(oldEntity, newEntity);
        if (changes.isEmpty()) {
            log.info("No changes detected between old and new entities. History item will not be saved.");
            return null;
        }
        var createdByUser = authorizedUserService.findAuthorizedUser().orElse(null);
        var history = historyMapper.buildHistory(entityId, entityType, linkedEntityId, linkedEntityType,
                operationType, action, changes, createdByUser);
        historyVisibilityService.restrictVisibility(history);
        return save(history);
    }

    private History save(History history) {
        try {
            return historyRepository.save(history);
        } catch (DataAccessException e) {
            throw new HistoryException(HistoryExceptionCode.HISTORY_CANNOT_BE_SAVED, e);
        }
    }

    private <T extends BaseEntityHistoryDto> List<HistoryChangeItem> generateChanges(T oldEntity, T newEntity) {
        return compareJsonNodes("", toJsonNode(oldEntity), toJsonNode(newEntity));
    }

    private JsonNode toJsonNode(BaseEntityHistoryDto entity) {
        try {
            return objectMapper.readTree(objectMapper.writeValueAsString(entity));
        } catch (JacksonException e) {
            throw new HistoryException(HistoryExceptionCode.HISTORY_CANNOT_BE_SAVED, e);
        }
    }

    private List<HistoryChangeItem> compareJsonNodes(String field, JsonNode oldNode, JsonNode newNode) {
        if (oldNode.isObject() && newNode.isObject()) {
            return compareObjectNodes(oldNode, newNode);
        }
        if (oldNode.isArray() && newNode.isArray()) {
            return compareArrayNodes(field, oldNode, newNode);
        }
        if (!oldNode.equals(newNode)) {
            return List.of(historyMapper.buildChangeItem(field, oldNode, newNode));
        }
        return List.of();
    }

    private List<HistoryChangeItem> compareObjectNodes(JsonNode oldNode, JsonNode newNode) {
        var newChanges = oldNode.propertyNames().stream()
                .map(fieldName -> {
                    var oldValue = oldNode.get(fieldName);
                    var newValue = newNode.get(fieldName);
                    if (newValue != null && !oldValue.equals(newValue)) {
                        return historyMapper.buildChangeItem(fieldName, oldValue, newValue);
                    }
                    if (newValue == null) {
                        return historyMapper.buildOldValueChangeItem(fieldName, oldValue);
                    }
                    return null;
                })
                .toList();
        var removedChanges = newNode.propertyNames().stream()
                .map(fieldName -> {
                    var oldValue = oldNode.get(fieldName);
                    if (oldValue != null) {
                        return null;
                    }
                    var newValue = newNode.get(fieldName);
                    return historyMapper.buildNewValueChangeItem(fieldName, newValue);
                })
                .toList();
        return Stream.of(newChanges, removedChanges)
                .flatMap(Collection::stream)
                .filter(Objects::nonNull)
                .toList();
    }

    private List<HistoryChangeItem> compareArrayNodes(String field, JsonNode oldNode, JsonNode newNode) {
        int oldSize = oldNode.size();
        int newSize = newNode.size();
        var removedElements = handleRemovedElements(field, oldNode, oldSize, newSize);
        var addedElements = handleAddedElements(field, newNode, oldSize, newSize);
        var arrayChanges = compareArrayItems(field, oldNode, newNode, Math.min(oldSize, newSize));
        return Stream.of(removedElements, addedElements, arrayChanges)
                .flatMap(Collection::stream)
                .toList();
    }

    private List<HistoryChangeItem> handleRemovedElements(String field, JsonNode oldNode, int oldSize, int newSize) {
        if (oldSize <= newSize) {
            return List.of();
        }
        var elementsRemoved = objectMapper.createArrayNode();
        IntStream.range(newSize, oldSize)
                .forEach(i -> elementsRemoved.add(oldNode.get(i)));
        return List.of(historyMapper.buildRemovedElementsChangeItem(field, elementsRemoved));
    }

    private List<HistoryChangeItem> handleAddedElements(String field, JsonNode newNode, int oldSize, int newSize) {
        if (newSize <= oldSize) {
            return List.of();
        }
        var elementsAdded = objectMapper.createArrayNode();
        IntStream.range(oldSize, newSize)
                .forEach(i -> elementsAdded.add(newNode.get(i)));
        return List.of(historyMapper.buildAddedElementsChangeItem(field, elementsAdded));
    }

    private List<HistoryChangeItem> compareArrayItems(String field, JsonNode oldNode, JsonNode newNode, int size) {
        return IntStream.range(0, size)
                .filter(i -> !oldNode.get(i).equals(newNode.get(i)))
                .mapToObj(i -> compareJsonNodes(field, oldNode.get(i), newNode.get(i)))
                .flatMap(Collection::stream)
                .toList();
    }
}
