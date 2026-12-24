package ust.servicetool.service.security.domain.registration.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;
import ust.servicetool.service.security.domain.registration.UserRegistrationToken;
import ust.servicetool.service.security.domain.registration.dto.UserRegistrationDto;
import ust.servicetool.service.security.domain.registration.exception.code.RegistrationExceptionCode;
import ust.servicetool.service.security.domain.registration.mapper.UserRegistrationTokenMapper;
import ust.servicetool.service.security.domain.registration.repository.UserRegistrationTokenRepository;
import ust.servicetool.service.security.domain.registration.service.UserRegistrationService;
import ust.servicetool.service.security.domain.service.HashService;

import java.time.ZonedDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserRegistrationServiceImpl implements UserRegistrationService {

    private final UserRegistrationTokenRepository userRegistrationTokenRepository;
    private final UserRegistrationTokenMapper userRegistrationTokenMapper;
    private final HashService hashService;
    @Setter(onMethod_ = {@Autowired, @Lazy})
    private UserAuthService userAuthService;

    @Override
    public Optional<UserRegistrationToken> findActiveByTokenHash(String tokenHash) {
        return userRegistrationTokenRepository.findActiveByTokenHash(tokenHash);
    }

    @Override
    public Optional<UserRegistrationToken> findActiveByToken(String token) {
        var tokenHash = hashService.hash(token);
        return findActiveByTokenHash(tokenHash);
    }

    @Override
    public UserRegistrationToken getActiveByTokenHashOrThrow(String tokenHash) {
        return findActiveByTokenHash(tokenHash)
                .orElseThrow(() -> new ValidationException(RegistrationExceptionCode.TOKEN_IS_INVALID));
    }

    @Override
    public UserRegistrationToken getActiveByTokenOrThrow(String token) {
        var tokenHash = hashService.hash(token);
        return getActiveByTokenHashOrThrow(tokenHash);
    }

    @Override
    public boolean existsActiveByTokenHash(String tokenHash) {
        return userRegistrationTokenRepository.existsActiveByTokenHash(tokenHash);
    }

    @Override
    public UserRegistrationToken createToken(UserAuth savedUserAuth, String tokenHash) {
        var expiresAt = ZonedDateTime.now().plusDays(REGISTRATION_TOKEN_VALIDITY_DAYS);
        var registrationToken = userRegistrationTokenMapper.buildEntity(savedUserAuth, tokenHash, expiresAt, false);
        return userRegistrationTokenRepository.save(registrationToken);
    }

    @Override
    @Transactional
    public UserAuth registerUser(UserRegistrationDto userRegistrationDto) {
        var token = userRegistrationDto.getToken();
        var registrationToken = getActiveByTokenOrThrow(token);
        var userAuth = registrationToken.getUserAuth();
        var password = userRegistrationDto.getPassword();
        var savedUserAuth = userAuthService.enableAuth(userAuth, password);
        registrationToken.setUserAuth(savedUserAuth);
        registrationToken.setUsed(true);
        userRegistrationTokenRepository.invalidateActiveByUserAuthId(savedUserAuth.getId());
        var savedRegistrationToken = userRegistrationTokenRepository.save(registrationToken);
        return savedRegistrationToken.getUserAuth();
    }

    @Override
    @Transactional
    public void invalidateActiveTokens(UserAuth userAuth) {
        userRegistrationTokenRepository.invalidateActiveByUserAuthId(userAuth.getId());
    }
}
