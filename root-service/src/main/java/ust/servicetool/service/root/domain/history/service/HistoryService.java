package ust.servicetool.service.root.domain.history.service;

import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.history.dto.HistorySearchResultDto;
import ust.servicetool.service.root.domain.history.filter.HistoryFilter;

import java.util.Optional;

public interface HistoryService {

    Optional<History> findById(Long id);

    History getByIdOrThrow(Long id);

    HistorySearchResultDto findAll(HistoryFilter filter);

    <T extends BaseEntityHistoryDto> History createHistoryForNewEntity(T newEntity, Long entityId,
                                                                       HistoryEntityType entityType,
                                                                       HistoryAction action);

    <T extends BaseEntityHistoryDto> History createHistoryForNewLinkedEntity(T newEntity, Long entityId,
                                                                             HistoryEntityType entityType,
                                                                             Long linkedEntityId,
                                                                             HistoryEntityType linkedEntityType,
                                                                             HistoryAction action);

    <T extends BaseEntityHistoryDto> History createHistoryForUpdatedEntity(T oldEntity, T newEntity, Long entityId,
                                                                           HistoryEntityType entityType,
                                                                           HistoryAction action);

    <T extends BaseEntityHistoryDto> History createHistoryForUpdatedLinkedEntity(T oldEntity, T newEntity, Long entityId,
                                                                                 HistoryEntityType entityType,
                                                                                 Long linkedEntityId,
                                                                                 HistoryEntityType linkedEntityType,
                                                                                 HistoryAction action);

    <T extends BaseEntityHistoryDto> History createHistoryForDeletedEntity(T oldEntity, T newEntity, Long entityId,
                                                                           HistoryEntityType entityType,
                                                                           HistoryAction action);

    <T extends BaseEntityHistoryDto> History createHistoryForDeletedLinkedEntity(T oldEntity, T newEntity, Long entityId,
                                                                                 HistoryEntityType entityType,
                                                                                 Long linkedEntityId,
                                                                                 HistoryEntityType linkedEntityType,
                                                                                 HistoryAction action);

    <T extends BaseEntityHistoryDto> History createHistoryForDeletedEntity(T oldEntity, Long entityId,
                                                                           HistoryEntityType entityType,
                                                                           HistoryAction action);

    <T extends BaseEntityHistoryDto> History createHistoryForDeletedLinkedEntity(T oldEntity, Long entityId,
                                                                                 HistoryEntityType entityType,
                                                                                 Long linkedEntityId,
                                                                                 HistoryEntityType linkedEntityType,
                                                                                 HistoryAction action);

    <T extends BaseEntityHistoryDto> History createHistory(T oldEntity, T newEntity,
                                                           Long entityId, HistoryEntityType entityType,
                                                           Long linkedEntityId, HistoryEntityType linkedEntityType,
                                                           HistoryOperationType operationType,
                                                           HistoryAction action);
}
