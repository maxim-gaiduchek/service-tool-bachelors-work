package ust.servicetool.service.security.domain.auth.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ust.servicetool.common.security.domain.user.utils.UserCredentialsUtils;
import ust.servicetool.common.services.amqp.domain.security.dto.UserCredentialsDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.utils.GenerationUtils;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.exception.code.UserAuthExceptionCode;
import ust.servicetool.service.security.domain.auth.mapper.UserAuthMapper;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;
import ust.servicetool.service.security.domain.exception.ErrorParamMapper;
import ust.servicetool.service.security.notification.service.NotificationService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserAuthServiceImpl implements UserAuthService {

    private final UserAuthRepository userAuthRepository;
    private final UserAuthMapper userAuthMapper;
    private final ErrorParamMapper errorParamMapper;
    private final NotificationService notificationService;

    @Override
    public Optional<UserAuth> findByLogin(String login) {
        return userAuthRepository.findByLoginAndAuthEnabledTrue(login);
    }

    @Override
    public Optional<UserAuth> findByUserIdAndAuthEnabled(Long userId) {
        return userAuthRepository.findByUserIdAndAuthEnabledTrue(userId);
    }

    @Override
    public Optional<UserAuth> findByUserId(Long userId) {
        return userAuthRepository.findByUserId(userId);
    }

    @Override
    public UserAuth getByUserIdOrThrow(Long userId) {
        return findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(UserAuthExceptionCode.USER_AUTH_FOR_USER_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(userId)));
    }

    @Override
    public UserAuth create(UserCredentialsDto userCredentialsDto) {
        checkLoginExistence(userCredentialsDto.getLogin(), userCredentialsDto.getUserId());
        checkCredentialsCreationPossibility(userCredentialsDto);
        var password = fetchOrGeneratePassword(userCredentialsDto);
        var userAuth = userAuthMapper.toEntity(userCredentialsDto, password);
        sendCredentialsEmail(userCredentialsDto, password);
        return userAuthRepository.save(userAuth);
    }

    @Override
    public UserAuth update(UserCredentialsDto userCredentialsDto) {
        checkLoginExistence(userCredentialsDto.getLogin(), userCredentialsDto.getUserId());
        checkCredentialsUpdatePossibility(userCredentialsDto);
        return findByUserId(userCredentialsDto.getUserId())
                .map(userAuth -> {
                    var password = fetchOrGeneratePassword(userCredentialsDto);
                    userAuthMapper.update(userAuth, userCredentialsDto, password);
                    return userAuthRepository.save(userAuth);
                })
                .orElseGet(() -> create(userCredentialsDto));
    }

    private void checkLoginExistence(String login, Long userId) {
        if (login == null) {
            return;
        }
        if (userId == null && userAuthRepository.existsByLogin(login)) {
            throw new ValidationException(UserAuthExceptionCode.LOGIN_ALREADY_EXISTS);
        }
        if (userId != null && userAuthRepository.existsByLoginAndUserIdNot(login, userId)) {
            throw new ValidationException(UserAuthExceptionCode.LOGIN_ALREADY_EXISTS);
        }
    }

    private void checkCredentialsCreationPossibility(UserCredentialsDto userCredentialsDto) {
        var authEnabled = userCredentialsDto.isAuthEnabled();
        if (!authEnabled) {
            return;
        }
        var login = userCredentialsDto.getLogin();
        var password = userCredentialsDto.getPassword();
        var generatePassword = userCredentialsDto.getGeneratePassword();
        if (UserCredentialsUtils.areCredentialsNotFull(login, password, generatePassword)) {
            throw new ValidationException(UserAuthExceptionCode.LOGIN_OR_PASSWORD_ARE_EMPTY);
        }
    }

    private void checkCredentialsUpdatePossibility(UserCredentialsDto userCredentialsDto) {
        var authEnabled = userCredentialsDto.isAuthEnabled();
        var login = userCredentialsDto.getLogin();
        var password = userCredentialsDto.getPassword();
        var generatePassword = userCredentialsDto.getGeneratePassword();
        if (!authEnabled || UserCredentialsUtils.areCredentialsEmpty(login, password, generatePassword)) {
            return;
        }
        if (UserCredentialsUtils.areCredentialsNotFull(login, password, generatePassword)) {
            throw new ValidationException(UserAuthExceptionCode.LOGIN_OR_PASSWORD_ARE_EMPTY);
        }
    }

    private String fetchOrGeneratePassword(UserCredentialsDto userCredentialsDto) {
        if (Boolean.TRUE.equals(userCredentialsDto.getGeneratePassword())) {
            return GenerationUtils.generateUserPassword();
        }
        return userCredentialsDto.getPassword();
    }

    private void sendCredentialsEmail(UserCredentialsDto userCredentialsDto, String password) {
        if (!Boolean.TRUE.equals(userCredentialsDto.getSendMail())) {
            return;
        }
        var login = userCredentialsDto.getLogin();
        var emailRequestDto = userAuthMapper.toCredentialsEmailRequestDto(userCredentialsDto.getEmail(), login,
                password);
        notificationService.sendCredentials(emailRequestDto);
    }
}
