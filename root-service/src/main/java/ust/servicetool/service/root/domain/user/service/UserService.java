package ust.servicetool.service.root.domain.user.service;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.dto.UserSettingsDto;

import java.util.List;
import java.util.Optional;

public interface UserService {

    Optional<User> findById(Long id);

    User getByIdOrThrow(Long id);

    User getByIdAndRoleOrThrow(Long id, Role role);

    List<User> findAllByIds(Iterable<Long> ids);

    List<User> getAllByIdOrThrow(Iterable<Long> ids);

    User updateCurrentRole(Long id, Role role);

    User updateSettings(Long id, UserSettingsDto userSettingsDto);

    void createCredentials(User user, boolean authEnabled, String login, String password, Boolean sendMail,
                           Boolean generatePassword);

    void updateCredentials(User user, boolean oldAuthEnabled, boolean authEnabled, String login, String password,
                           Boolean generatePassword);
}
