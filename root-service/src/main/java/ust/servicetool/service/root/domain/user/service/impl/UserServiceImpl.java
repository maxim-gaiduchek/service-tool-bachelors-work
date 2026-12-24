package ust.servicetool.service.root.domain.user.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.dto.UserSettingsDto;
import ust.servicetool.service.root.domain.user.exception.code.UserExceptionCode;
import ust.servicetool.service.root.domain.user.mapper.UserMapper;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.service.UserEventProducer;
import ust.servicetool.service.root.domain.user.service.UserHistoryService;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.service.SecurityService;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ErrorParamMapper errorParamMapper;
    private final UserMapper userMapper;
    private final SecurityService securityService;
    private final UserEventProducer userEventProducer;
    private final SecurityProvider securityProvider;

    @Setter(onMethod_ = {@Autowired, @Lazy})
    private UserHistoryService userHistoryService;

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
                throw new EntityNotFoundException(UserExceptionCode.USER_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    public User updateCurrentRole(Long id, Role role) {
        var user = getByIdOrThrow(id);
        checkIsNotDeleted(user);
        if (!user.getRoles().contains(role)) {
            throw new ValidationException(UserExceptionCode.USER_CURRENT_ROLE_CANNOT_BE_CHANGED,
                    errorParamMapper.mapToParamDto(user),
                    errorParamMapper.mapToParamDto(role));
        }
        user.setCurrentRole(role);
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User updateSettings(Long id, UserSettingsDto userSettingsDto) {
        var user = getByIdOrThrow(id);
        checkIsNotDeleted(user);
        checkEmailCanBeChanged(user, userSettingsDto.getEmail());
        var oldUserHistoryDto = userHistoryService.toHistoryDto(user);
        userMapper.update(user, userSettingsDto);
        var updatedUser = userRepository.save(user);
        publishUserUpdate(updatedUser);
        userHistoryService.createHistoryForUpdatedUserSettings(oldUserHistoryDto, updatedUser);
        return updatedUser;
    }

    @Override
    @Transactional
    public User updateUserAuthInfo(UserAuthUpdateDto userAuthUpdateDto) {
        var user = getByIdOrThrow(userAuthUpdateDto.getUserId());
        var oldUserHistoryDto = userHistoryService.toHistoryDto(user);
        userMapper.updateAuthInfo(user, userAuthUpdateDto);
        var updatedUser = userRepository.save(user);
        userHistoryService.createHistoryForUpdatedUser(oldUserHistoryDto, updatedUser);
        return updatedUser;
    }

    @Override
    public void createCredentials(User user, UserCredentialsDto credentialsDto) {
        if (credentialsDto == null) {
            return;
        }
        var createCredentialsDto = credentialsDto.toBuilder()
                .userId(user.getId())
                .email(user.getEmail())
                .build();
        securityService.createCredentials(createCredentialsDto);
    }

    @Override
    public void updateCredentials(User user, UserCredentialsDto credentialsDto, boolean oldAuthEnabled) {
        if (credentialsDto == null
            || Boolean.TRUE.equals(credentialsDto.getAuthEnabled()) == Boolean.TRUE.equals(oldAuthEnabled)) {
            return;
        }
        var updateCredentialsDto = credentialsDto.toBuilder()
                .userId(user.getId())
                .build();
        securityService.updateCredentials(updateCredentialsDto);
    }

    @Override
    public void publishUserUpdate(User user) {
        var userUpdateDto = userMapper.toUserUpdateDto(user);
        publishUserUpdate(userUpdateDto);
    }

    @Override
    public void publishUserUpdate(UserUpdateDto userUpdateDto) {
        userEventProducer.publishUserUpdateEvent(userUpdateDto);
    }

    @Override
    @Transactional
    public void delete(User user) {
        checkDeletionPossibility(user);
        user.setDeleted(true);
        user.setAuthEnabled(false);
        var deletedUser = userRepository.save(user);
        publishUserUpdate(deletedUser);
    }

    @Override
    public void checkEmailCanBeChanged(User user, String newEmail) {
        if (!Objects.equals(user.getEmail(), newEmail)) {
            securityService.checkEmailAvailability(user.getId(), newEmail);
        }
    }

    @Override
    public void checkIsNotDeleted(User user) {
        if (Boolean.TRUE.equals(user.getDeleted())) {
            throw new StateConflictException(UserExceptionCode.USER_IS_DELETED,
                    errorParamMapper.mapToParamDto(user));
        }
    }

    private void checkDeletionPossibility(User user) {
        checkIsNotDeleted(user);
        if (Objects.equals(user.getId(), securityProvider.fetchUserId())) {
            throw new ValidationException(UserExceptionCode.USER_CANNOT_DELETE_THEMSELVES,
                    errorParamMapper.mapToParamDto(user));
        }
    }
}
