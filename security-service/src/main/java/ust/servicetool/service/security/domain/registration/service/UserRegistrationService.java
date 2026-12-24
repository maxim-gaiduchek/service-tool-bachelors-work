package ust.servicetool.service.security.domain.registration.service;

import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.registration.UserRegistrationToken;
import ust.servicetool.service.security.domain.registration.dto.UserRegistrationDto;

import java.util.Optional;

public interface UserRegistrationService {

    long REGISTRATION_TOKEN_VALIDITY_DAYS = 1L;

    Optional<UserRegistrationToken> findActiveByTokenHash(String tokenHash);

    Optional<UserRegistrationToken> findActiveByToken(String token);

    UserRegistrationToken getActiveByTokenHashOrThrow(String tokenHash);

    UserRegistrationToken getActiveByTokenOrThrow(String token);

    boolean existsActiveByTokenHash(String tokenHash);

    UserRegistrationToken createToken(UserAuth savedUserAuth, String tokenHash);

    UserAuth registerUser(UserRegistrationDto userRegistrationDto);

    void invalidateActiveTokens(UserAuth userAuth);
}
