package ust.servicetool.service.root.domain.user.service;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;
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

    User updateUserAuthInfo(UserAuthUpdateDto userAuthUpdateDto);

    void createCredentials(User user, UserCredentialsDto credentialsDto);

    void updateCredentials(User user, UserCredentialsDto credentialsDto, boolean oldAuthEnabled);

    void publishUserUpdate(User user);

    void publishUserUpdate(UserUpdateDto userUpdateDto);

    void delete(User user);

    void checkIsNotDeleted(User user);

    void checkEmailCanBeChanged(User user, String newEmail);
}
