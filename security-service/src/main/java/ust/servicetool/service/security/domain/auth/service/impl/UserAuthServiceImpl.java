package ust.servicetool.service.security.domain.auth.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.UserRegistrationType;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.exception.code.UserAuthExceptionCode;
import ust.servicetool.service.security.domain.auth.mapper.UserAuthMapper;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.auth.service.UserAuthEventProducer;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;
import ust.servicetool.service.security.domain.auth.strategy.registration.UserRegistrationStrategy;
import ust.servicetool.service.security.domain.exception.ErrorParamMapper;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.service.RefreshSessionService;
import ust.servicetool.service.security.domain.registration.service.UserRegistrationService;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserAuthServiceImpl implements UserAuthService {

    private final UserAuthRepository userAuthRepository;
    private final UserAuthMapper userAuthMapper;
    private final PasswordEncoder passwordEncoder;
    private final ErrorParamMapper errorParamMapper;
    private final UserAuthEventProducer userAuthEventProducer;
    private final RefreshSessionService refreshSessionService;
    private final UserRegistrationService userRegistrationService;

    private final List<UserRegistrationStrategy> userRegistrationStrategies;
    private final Map<UserRegistrationType, UserRegistrationStrategy> userRegistrationStrategyMap =
            new EnumMap<>(UserRegistrationType.class);

    @PostConstruct
    private void init() {
        userRegistrationStrategyMap.putAll(
                userRegistrationStrategies.stream()
                        .collect(Collectors.toMap(UserRegistrationStrategy::getRegistrationType, Function.identity()))
        );
    }

    @Override
    public Optional<UserAuth> findByUserId(Long userId) {
        return userAuthRepository.findByUserId(userId);
    }

    @Override
    public Optional<UserAuth> findByUserIdAndAuthEnabled(Long userId) {
        return userAuthRepository.findByUserIdAndAuthEnabledTrue(userId);
    }

    @Override
    public Optional<UserAuth> findByLoginAndAuthEnabled(String login) {
        return userAuthRepository.findByLoginAndAuthEnabledTrue(login);
    }

    @Override
    public Optional<UserAuth> findByEmailAndAuthEnabled(String email) {
        return userAuthRepository.findByEmailAndAuthEnabledTrue(email);
    }

    @Override
    public UserAuth getByUserIdOrThrow(Long userId) {
        return findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(UserAuthExceptionCode.USER_AUTH_FOR_USER_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(userId)));
    }

    @Override
    public UserAuth getByEmailAndAuthEnabledOrThrow(String email) {
        return findByEmailAndAuthEnabled(email)
                .orElseThrow(() -> new EntityNotFoundException(UserAuthExceptionCode.USER_AUTH_WITH_EMAIL_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(email)));
    }

    @Override
    public UserAuth create(UserCredentialsDto userCredentialsDto) {
        return Optional.ofNullable(userRegistrationStrategyMap.get(userCredentialsDto.getRegistrationType()))
                .map(strategy -> strategy.createAndSaveUserAuth(userCredentialsDto))
                .orElse(null);
    }

    @Override
    @Transactional
    public UserAuth update(UserCredentialsDto userCredentialsDto) {
        return findByUserId(userCredentialsDto.getUserId())
                .map(userAuth -> updateUserAuthCredentials(userAuth, userCredentialsDto))
                .orElseGet(() -> create(userCredentialsDto));
    }

    @Override
    @Transactional
    public UserAuth updateUserInfo(UserUpdateDto userUpdateDto) {
        var userAuth = getByUserIdOrThrow(userUpdateDto.getId());
        userAuthMapper.updateUserInfo(userAuth, userUpdateDto);
        if (Boolean.TRUE.equals(userUpdateDto.getDeleted())) {
            userAuth.setAuthEnabled(false);
            userAuth.setPassword(null);
        }
        var savedUserAuth = userAuthRepository.save(userAuth);
        if (Boolean.TRUE.equals(userUpdateDto.getDeleted())) {
            refreshSessionService.revokeAllByUserId(savedUserAuth.getUserId(), RefreshSessionRevokeReason.USER_DELETED);
            userRegistrationService.invalidateActiveTokens(savedUserAuth);
        }
        return savedUserAuth;
    }

    @Override
    @Transactional
    public UserAuth enableAuth(UserAuth userAuth, String rawPassword) {
        var encodedPassword = passwordEncoder.encode(rawPassword);
        userAuthMapper.updatePasswordAndAuthEnabled(userAuth, encodedPassword, true);
        var savedUserAuth = userAuthRepository.save(userAuth);
        publishUserAuthUpdate(savedUserAuth);
        return savedUserAuth;
    }

    @Override
    public UserAuth upgradeUserPasswordEncoding(UserAuth userAuth, String rawPassword) {
        var encodedPassword = userAuth.getPassword();
        if (!passwordEncoder.matches(rawPassword, encodedPassword)) {
            throw new IllegalArgumentException("rawPassword must match encodedPassword in userAuth");
        }
        if (!passwordEncoder.upgradeEncoding(encodedPassword)) {
            return userAuth;
        }
        var newEncodedPassword = passwordEncoder.encode(rawPassword);
        userAuth.setPassword(newEncodedPassword);
        return userAuthRepository.save(userAuth);
    }

    private UserAuth updateUserAuthCredentials(UserAuth userAuth, UserCredentialsDto userCredentialsDto) {
        userAuthMapper.updateUserCredentials(userAuth, userCredentialsDto);
        var savedUserAuth = userAuthRepository.save(userAuth);
        if (Boolean.FALSE.equals(userCredentialsDto.getAuthEnabled())) {
            refreshSessionService.revokeAllByUserId(savedUserAuth.getUserId(), RefreshSessionRevokeReason.USER_AUTH_DISABLED);
            userRegistrationService.invalidateActiveTokens(savedUserAuth);
        }
        return savedUserAuth;
    }

    private void publishUserAuthUpdate(UserAuth userAuth) {
        var userAuthUpdateDto = userAuthMapper.toUserAuthUpdateDto(userAuth);
        userAuthEventProducer.publishUserAuthUpdateEvent(userAuthUpdateDto);
    }
}
