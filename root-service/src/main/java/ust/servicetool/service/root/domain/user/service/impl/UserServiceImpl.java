package ust.servicetool.service.root.domain.user.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.user.utils.UserCredentialsUtils;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.dto.UserSettingsDto;
import ust.servicetool.service.root.domain.user.exception.code.UserExceptionCode;
import ust.servicetool.service.root.domain.user.mapper.UserMapper;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.service.SecurityService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ErrorParamMapper errorParamMapper;
    private final UserMapper userMapper;
    private final SecurityService securityService;

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(UserExceptionCode.USER_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public User getByIdAndRoleOrThrow(Long id, Role role) {
        return userRepository.findByIdAndRole(id, role)
                .orElseThrow(() -> new EntityNotFoundException(UserExceptionCode.USER_WITH_ROLE_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id),
                        errorParamMapper.mapToParamDto(role)));
    }

    @Override
    public List<User> findAllByIds(Iterable<Long> ids) {
        return userRepository.findAllById(ids);
    }

    @Override
    public List<User> getAllByIdOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(UserExceptionCode.USER_WITH_ROLE_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    public User updateCurrentRole(Long id, Role role) {
        var user = getByIdOrThrow(id);
        if (!user.getRoles().contains(role)) {
            throw new ValidationException(UserExceptionCode.USER_CURRENT_ROLE_CANNOT_BE_CHANGED,
                    errorParamMapper.mapToParamDto(user),
                    errorParamMapper.mapToParamDto(role));
        }
        user.setCurrentRole(role);
        return userRepository.save(user);
    }

    @Override
    public User updateSettings(Long id, UserSettingsDto userSettingsDto) {
        var user = getByIdOrThrow(id);
        userMapper.update(user, userSettingsDto);
        return userRepository.save(user);
    }

    @Override
    public void createCredentials(User user, boolean authEnabled, String login, String password, Boolean sendMail,
                                  Boolean generatePassword) {
        checkCredentialsCreationPossibility(authEnabled, login, password, generatePassword);
        var credentialsDto = userMapper.buildCredentialsDto(user.getId(), true, login, password,
                user.getEmail(), sendMail, generatePassword);
        securityService.sendCreateCredentials(credentialsDto);
    }

    @Override
    public void updateCredentials(User user, boolean oldAuthEnabled, boolean authEnabled, String login, String password,
                                  Boolean generatePassword) {
        checkCredentialsUpdatePossibility(oldAuthEnabled, authEnabled, login, password, generatePassword);
        if (authEnabled && oldAuthEnabled &&
            UserCredentialsUtils.areCredentialsEmpty(login, password, generatePassword)) {
            return;
        }
        var credentialsDto = userMapper.buildCredentialsDto(user.getId(), authEnabled, login, password, user.getEmail(),
                generatePassword);
        securityService.sendUpdateCredentials(credentialsDto);
    }

    private void checkCredentialsCreationPossibility(boolean authEnabled, String login, String password,
                                                     Boolean generatePassword) {
        if (!authEnabled) {
            return;
        }
        if (UserCredentialsUtils.areCredentialsNotFull(login, password, generatePassword)) {
            throw new ValidationException(UserExceptionCode.LOGIN_OR_PASSWORD_ARE_EMPTY);
        }
    }

    private void checkCredentialsUpdatePossibility(boolean oldAuthEnabled, boolean authEnabled, String login,
                                                   String password, Boolean generatePassword) {
        if (!authEnabled) {
            return;
        }
        if (!oldAuthEnabled) {
            checkCredentials(login, password, generatePassword);
            return;
        }
        if (UserCredentialsUtils.areCredentialsEmpty(login, password, generatePassword)) {
            return;
        }
        checkCredentials(login, password, generatePassword);
    }

    private void checkCredentials(String login, String password, Boolean generatePassword) {
        if (UserCredentialsUtils.areCredentialsNotFull(login, password, generatePassword)) {
            throw new ValidationException(UserExceptionCode.LOGIN_OR_PASSWORD_ARE_EMPTY);
        }
    }
}
