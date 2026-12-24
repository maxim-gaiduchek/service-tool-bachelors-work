package ust.servicetool.service.security.domain.recovery.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.utils.GenerationUtils;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.exception.code.UserAuthExceptionCode;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;
import ust.servicetool.service.security.domain.exception.ErrorParamMapper;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.service.RefreshSessionService;
import ust.servicetool.service.security.domain.recovery.PasswordRecoveryToken;
import ust.servicetool.service.security.domain.recovery.dto.PasswordRecoveryPasswordDto;
import ust.servicetool.service.security.domain.recovery.dto.PasswordRecoveryRequestDto;
import ust.servicetool.service.security.domain.recovery.exception.code.PasswordRecoveryExceptionCode;
import ust.servicetool.service.security.domain.recovery.mapper.PasswordRecoveryTokenMapper;
import ust.servicetool.service.security.domain.recovery.repository.PasswordRecoveryTokenRepository;
import ust.servicetool.service.security.domain.recovery.service.PasswordRecoveryService;
import ust.servicetool.service.security.domain.service.HashService;
import ust.servicetool.service.security.notification.service.NotificationService;

import java.time.ZonedDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PasswordRecoveryServiceImpl implements PasswordRecoveryService {

    private static final int RECOVERY_TOKEN_LENGTH = 128;
    private static final long RECOVERY_TOKEN_VALIDITY_DAYS = 1L;
    private static final long RECOVERY_REQUEST_COOLDOWN_MINUTES = 5L;

    private final PasswordRecoveryTokenRepository passwordRecoveryTokenRepository;
    private final PasswordRecoveryTokenMapper passwordRecoveryTokenMapper;
    private final UserAuthService userAuthService;
    private final HashService hashService;
    private final NotificationService notificationService;
    private final ErrorParamMapper errorParamMapper;
    private final RefreshSessionService refreshSessionService;

    @Override
    public boolean existsActiveByToken(String token) {
        var tokenHash = hashService.hash(token);
        return passwordRecoveryTokenRepository.existsActiveByTokenHash(tokenHash);
    }

    @Override
    @Transactional
    public void createAndSendToken(PasswordRecoveryRequestDto requestDto) {
        userAuthService.findByEmailAndAuthEnabled(requestDto.getEmail())
                .filter(this::isRecoveryRequestAllowed)
                .ifPresent(this::createAndSendToken);
    }

    private boolean isRecoveryRequestAllowed(UserAuth userAuth) {
        var cooldownStart = ZonedDateTime.now().minusMinutes(RECOVERY_REQUEST_COOLDOWN_MINUTES);
        return !passwordRecoveryTokenRepository.existsActiveByUserAuthIdAndCreatedAtAfter(userAuth.getId(),
                cooldownStart);
    }

    private void createAndSendToken(UserAuth userAuth) {
        passwordRecoveryTokenRepository.invalidateActiveByUserAuthId(userAuth.getId());
        var expiresAt = ZonedDateTime.now().plusDays(RECOVERY_TOKEN_VALIDITY_DAYS);
        var tokenPair = generateTokenAndHash();
        var token = tokenPair.getLeft();
        var tokenHash = tokenPair.getRight();
        var recoveryToken = passwordRecoveryTokenMapper.buildEntity(userAuth, tokenHash, expiresAt, false);
        passwordRecoveryTokenRepository.save(recoveryToken);
        var emailRequest = passwordRecoveryTokenMapper.buildEmailRequestDto(token, userAuth.getEmail(),
                RECOVERY_TOKEN_VALIDITY_DAYS);
        notificationService.sendPasswordRecovery(emailRequest);
    }

    @Override
    @Transactional
    public void setNewPassword(PasswordRecoveryPasswordDto passwordDto) {
        var recoveryToken = checkAndFindRecoveryToken(passwordDto.getToken())
                .orElseThrow(() -> new ValidationException(PasswordRecoveryExceptionCode.TOKEN_IS_INVALID));
        checkPasswordUpdatePossibility(recoveryToken.getUserAuth());
        var savedUserAuth = userAuthService.enableAuth(recoveryToken.getUserAuth(), passwordDto.getPassword());
        recoveryToken.setUsed(true);
        recoveryToken.setUserAuth(savedUserAuth);
        passwordRecoveryTokenRepository.invalidateActiveByUserAuthId(savedUserAuth.getId());
        passwordRecoveryTokenRepository.save(recoveryToken);
        refreshSessionService.revokeAllByUserId(savedUserAuth.getUserId(), RefreshSessionRevokeReason.PASSWORD_RECOVERED);
    }

    private Pair<String, String> generateTokenAndHash() {
        String token;
        String tokenHash;
        do {
            token = GenerationUtils.generateToken(RECOVERY_TOKEN_LENGTH);
            tokenHash = hashService.hash(token);
        } while (passwordRecoveryTokenRepository.existsActiveByTokenHash(tokenHash));
        return Pair.of(token, tokenHash);
    }

    private void checkPasswordUpdatePossibility(UserAuth userAuth) {
        if (!userAuth.getAuthEnabled()) {
            throw new ValidationException(UserAuthExceptionCode.USER_AUTH_FOR_USER_DOES_NOT_EXIST,
                    errorParamMapper.mapToParamDto(userAuth.getUserId()));
        }
    }

    private Optional<PasswordRecoveryToken> checkAndFindRecoveryToken(String token) {
        var tokenHash = hashService.hash(token);
        return passwordRecoveryTokenRepository.findActiveByTokenHash(tokenHash);
    }
}
