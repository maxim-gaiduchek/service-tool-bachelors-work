package ust.servicetool.service.root.domain.history.service;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryChangeItem;

import java.util.List;

public interface HistoryVisibilityService {

    void restrictVisibility(History history);

    List<HistoryChangeItem> filterChanges(HistoryAction action, List<HistoryChangeItem> changes, Role role);
}
