package ust.servicetool.service.security.domain.auth.strategy.registration;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.UserRegistrationType;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.utils.GenerationUtils;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.mapper.UserAuthMapper;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.auth.utils.UserAuthUtilsService;
import ust.servicetool.service.security.domain.registration.service.UserRegistrationService;
import ust.servicetool.service.security.domain.service.HashService;
import ust.servicetool.service.security.notification.service.NotificationService;

@Component
@RequiredArgsConstructor
public class UserRegistrationByUserStrategy implements UserRegistrationStrategy {

    private static final int REGISTRATION_TOKEN_LENGTH = 128;

    private final UserAuthRepository userAuthRepository;
    private final UserAuthMapper userAuthMapper;
    private final UserAuthUtilsService userAuthUtilsService;
    private final UserRegistrationService userRegistrationService;
    private final HashService hashService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public UserAuth createAndSaveUserAuth(UserCredentialsDto userCredentialsDto) {
        var login = userCredentialsDto.getLogin();
        var email = userCredentialsDto.getEmail();
        var userId = userCredentialsDto.getUserId();
        userAuthUtilsService.checkLoginExistence(login, userId);
        userAuthUtilsService.checkEmailExistence(email, userId);
        var userAuth = userAuthMapper.buildEntity(userId, login, email, false);
        var savedUserAuth = userAuthRepository.save(userAuth);
        var tokenPair = generateTokenAndHash();
        var token = tokenPair.getLeft();
        var tokenHash = tokenPair.getRight();
        var registrationToken = userRegistrationService.createToken(savedUserAuth, tokenHash);
        var updatedUserAuth = registrationToken.getUserAuth();
        sendRegistrationLinkEmail(updatedUserAuth.getEmail(), token);
        return updatedUserAuth;
    }

    private Pair<String, String> generateTokenAndHash() {
        String token;
        String tokenHash;
        do {
            token = GenerationUtils.generateToken(REGISTRATION_TOKEN_LENGTH);
            tokenHash = hashService.hash(token);
        } while (userRegistrationService.existsActiveByTokenHash(tokenHash));
        return Pair.of(token, tokenHash);
    }

    public void sendRegistrationLinkEmail(String email, String token) {
        var emailRequestDto = userAuthMapper.toRegistrationLinkEmailRequestDto(email, token,
                UserRegistrationService.REGISTRATION_TOKEN_VALIDITY_DAYS);
        notificationService.sendRegistrationLink(emailRequestDto);
    }

    @Override
    public UserRegistrationType getRegistrationType() {
        return UserRegistrationType.USER_REGISTRATION;
    }
}
