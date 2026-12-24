package ust.servicetool.service.root.domain.user.service;

import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.user.User;

public interface UserHistoryService {

    BaseEntityHistoryDto toHistoryDto(User user);

    void createHistoryForNewUser(User user);

    void createHistoryForUpdatedUser(BaseEntityHistoryDto oldUserHistoryDto, User user);

    void createHistoryForUpdatedUserSettings(BaseEntityHistoryDto oldUserHistoryDto, User user);

    void createHistoryForDeletedUser(BaseEntityHistoryDto oldUserHistoryDto, User user);
}
