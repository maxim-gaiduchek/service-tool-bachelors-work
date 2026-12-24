package ust.servicetool.service.root.domain.history.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldHistoryDto;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldsHistoryDto;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldAccessService;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryChangeItem;
import ust.servicetool.service.root.domain.history.mapper.HistoryMapper;
import ust.servicetool.service.root.domain.history.service.HistoryVisibilityService;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HistoryVisibilityServiceImpl implements HistoryVisibilityService {

    private final HistoryMapper historyMapper;
    private final CustomFieldAccessService customFieldAccessService;
    private final ObjectMapper objectMapper;

    @Override
    public void restrictVisibility(History history) {
        if (!isRestricted(history.getAction())) {
            return;
        }
        var visibleRoles = Arrays.stream(Role.values())
                .filter(role -> !filterChanges(history.getAction(), history.getChanges(), role).isEmpty())
                .collect(Collectors.toSet());
        history.setRestricted(true);
        history.getVisibleRoles().addAll(visibleRoles);
    }

    @Override
    public List<HistoryChangeItem> filterChanges(HistoryAction action, List<HistoryChangeItem> changes, Role role) {
        if (!isRestricted(action)) {
            return changes;
        }
        return CollectionUtils.emptyIfNull(changes).stream()
                .map(change -> filterChange(change, role))
                .flatMap(Optional::stream)
                .toList();
    }

    private boolean isRestricted(HistoryAction action) {
        return HistoryAction.UPDATE_CUSTOM_FIELDS == action;
    }

    private Optional<HistoryChangeItem> filterChange(HistoryChangeItem change, Role role) {
        if (!CustomFieldsHistoryDto.Fields.customFields.equals(change.getFieldName())) {
            return Optional.empty();
        }
        var oldValue = filterCustomFields(change.getOldValue(), role);
        var newValue = filterCustomFields(change.getNewValue(), role);
        if (oldValue.equals(newValue)) {
            return Optional.empty();
        }
        return Optional.of(historyMapper.buildChangeItem(change.getFieldName(), oldValue, newValue));
    }

    private ArrayNode filterCustomFields(JsonNode customFields, Role role) {
        var visibleCustomFields = objectMapper.createArrayNode();
        if (customFields == null) {
            return visibleCustomFields;
        }
        for (var customField : customFields) {
            if (customFieldAccessService.isVisible(extractVisibleRoles(customField), role)) {
                visibleCustomFields.add(toVisibleCustomField(customField, role));
            }
        }
        return visibleCustomFields;
    }

    private JsonNode toVisibleCustomField(JsonNode customField, Role role) {
        var visibleCustomField = (ObjectNode) customField.deepCopy();
        if (!customFieldAccessService.canSeeVisibleRoles(role)) {
            visibleCustomField.remove(CustomFieldHistoryDto.Fields.visibleRoles);
        }
        return visibleCustomField;
    }

    private Set<Role> extractVisibleRoles(JsonNode customField) {
        var visibleRoleNames = new HashSet<String>();
        customField.path(CustomFieldHistoryDto.Fields.visibleRoles)
                .forEach(roleName -> visibleRoleNames.add(roleName.asText()));
        return Arrays.stream(Role.values())
                .filter(role -> visibleRoleNames.contains(role.name()))
                .collect(Collectors.toSet());
    }
}
