package ust.servicetool.service.root.domain.user.service.impl;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.mapper.ContactPersonMapper;
import ust.servicetool.service.root.domain.user.mapper.WorkerMapper;
import ust.servicetool.service.root.domain.user.service.UserHistoryService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserHistoryServiceImpl implements UserHistoryService {

    private final HistoryService historyService;
    private final WorkerMapper workerMapper;
    private final ContactPersonMapper contactPersonMapper;

    @Override
    public BaseEntityHistoryDto toHistoryDto(User user) {
        var unproxiedUser = Hibernate.unproxy(user);
        if (unproxiedUser instanceof Worker worker) {
            return workerMapper.toHistoryDto(worker);
        }
        if (unproxiedUser instanceof ContactPerson contactPerson) {
            return contactPersonMapper.toHistoryDto(contactPerson);
        }
        return null;
    }

    @Override
    public void createHistoryForNewUser(User user) {
        findUserHistoryType(user).ifPresent(type -> historyService.createHistoryForNewEntity(
                toHistoryDto(user), user.getId(), type.getEntityType(), type.getCreateAction()));
    }

    @Override
    public void createHistoryForUpdatedUser(BaseEntityHistoryDto oldUserHistoryDto, User user) {
        findUserHistoryType(user).ifPresent(type -> historyService.createHistoryForUpdatedEntity(
                oldUserHistoryDto, toHistoryDto(user), user.getId(), type.getEntityType(), type.getUpdateAction()));
    }

    @Override
    public void createHistoryForUpdatedUserSettings(BaseEntityHistoryDto oldUserHistoryDto, User user) {
        findUserHistoryType(user).ifPresent(type -> historyService.createHistoryForUpdatedEntity(
                oldUserHistoryDto, toHistoryDto(user), user.getId(), type.getEntityType(),
                type.getUpdateSettingsAction()));
    }

    @Override
    public void createHistoryForDeletedUser(BaseEntityHistoryDto oldUserHistoryDto, User user) {
        findUserHistoryType(user).ifPresent(type -> historyService.createHistoryForDeletedEntity(
                oldUserHistoryDto, toHistoryDto(user), user.getId(), type.getEntityType(), type.getDeleteAction()));
    }

    private Optional<UserHistoryType> findUserHistoryType(User user) {
        var unproxiedUser = Hibernate.unproxy(user);
        if (unproxiedUser instanceof Worker) {
            return Optional.of(UserHistoryType.WORKER);
        }
        if (unproxiedUser instanceof ContactPerson) {
            return Optional.of(UserHistoryType.CONTACT_PERSON);
        }
        return Optional.empty();
    }

    @RequiredArgsConstructor
    @Getter
    private enum UserHistoryType {

        WORKER(HistoryEntityType.WORKER, HistoryAction.CREATE_WORKER, HistoryAction.UPDATE_WORKER,
                HistoryAction.UPDATE_WORKER_SETTINGS, HistoryAction.DELETE_WORKER),
        CONTACT_PERSON(HistoryEntityType.CONTACT_PERSON, HistoryAction.CREATE_CONTACT_PERSON,
                HistoryAction.UPDATE_CONTACT_PERSON, HistoryAction.UPDATE_CONTACT_PERSON_SETTINGS,
                HistoryAction.DELETE_CONTACT_PERSON),
        ;

        private final HistoryEntityType entityType;
        private final HistoryAction createAction;
        private final HistoryAction updateAction;
        private final HistoryAction updateSettingsAction;
        private final HistoryAction deleteAction;
    }
}
