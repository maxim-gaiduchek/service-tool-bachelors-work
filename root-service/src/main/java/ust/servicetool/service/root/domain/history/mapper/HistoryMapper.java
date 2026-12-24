package ust.servicetool.service.root.domain.history.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryChangeItem;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import ust.servicetool.service.root.domain.history.dto.HistorySearchRequestDto;
import ust.servicetool.service.root.domain.history.dto.HistorySearchResultDto;
import ust.servicetool.service.root.domain.history.filter.HistoryFilter;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.mapper.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tools.jackson.databind.JsonNode;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {UserMapper.class})
public interface HistoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "restricted", ignore = true)
    @Mapping(target = "visibleRoles", ignore = true)
    @Mapping(target = "createdByUser", source = "createdByUser")
    History buildHistory(Long entityId, HistoryEntityType entityType, Long linkedEntityId,
                         HistoryEntityType linkedEntityType, HistoryOperationType operationType, HistoryAction action,
                         List<HistoryChangeItem> changes, User createdByUser);

    HistoryFilter requestToFilter(HistorySearchRequestDto requestDto);

    HistorySearchResultDto toSearchResultDto(Iterable<History> histories, Integer currentPage,
                                             Integer totalPages, Long totalMatches);

    HistoryChangeItem buildChangeItem(String fieldName, JsonNode oldValue, JsonNode newValue);

    HistoryChangeItem buildOldValueChangeItem(String fieldName, JsonNode oldValue);

    HistoryChangeItem buildNewValueChangeItem(String fieldName, JsonNode newValue);

    HistoryChangeItem buildAddedElementsChangeItem(String fieldName, JsonNode elementsAdded);

    HistoryChangeItem buildRemovedElementsChangeItem(String fieldName, JsonNode elementsRemoved);
}
