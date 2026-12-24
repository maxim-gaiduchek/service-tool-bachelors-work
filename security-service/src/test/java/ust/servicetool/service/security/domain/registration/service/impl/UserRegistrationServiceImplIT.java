package ust.servicetool.service.security.domain.registration.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;
import ust.servicetool.service.security.domain.registration.UserRegistrationToken;
import ust.servicetool.service.security.domain.registration.dto.UserRegistrationDto;
import ust.servicetool.service.security.domain.registration.repository.UserRegistrationTokenRepository;
import ust.servicetool.service.security.domain.registration.service.UserRegistrationService;
import ust.servicetool.service.security.domain.service.HashService;

import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.security.domain.auth.datafactory.UserAuthTestData.createTestUserAuth;

class UserRegistrationServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private UserRegistrationService userRegistrationService;
    @Autowired
    private UserAuthService userAuthService;
    @Autowired
    private UserAuthRepository userAuthRepository;
    @Autowired
    private UserRegistrationTokenRepository userRegistrationTokenRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private HashService hashService;

    @PersistenceContext
    private EntityManager entityManager;

    private UserAuth userAuth;

    @BeforeEach
    void setUp() {
        userRegistrationTokenRepository.deleteAll();
        userAuthRepository.deleteAll();

        userAuth = userAuthRepository.save(createTestUserAuth(1, false));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findActiveByTokenHash_shouldReturnToken_whenTokenIsActive() {
        var tokenHash = "active-token-hash";
        var registrationToken = createRegistrationToken(tokenHash, false, ZonedDateTime.now().plusDays(1));

        var result = userRegistrationService.findActiveByTokenHash(tokenHash);

        assertThat(result)
                .isPresent()
                .get()
                .extracting(UserRegistrationToken::getId)
                .isEqualTo(registrationToken.getId());
    }

    @Test
    void findActiveByTokenHash_shouldReturnEmpty_whenTokenDoesNotExist() {
        var tokenHash = "missing-token-hash";

        var result = userRegistrationService.findActiveByTokenHash(tokenHash);

        assertThat(result).isEmpty();
    }

    @Test
    void findActiveByTokenHash_shouldReturnEmpty_whenTokenIsUsed() {
        var tokenHash = "used-token-hash";
        createRegistrationToken(tokenHash, true, ZonedDateTime.now().plusDays(1));

        var result = userRegistrationService.findActiveByTokenHash(tokenHash);

        assertThat(result).isEmpty();
    }

    @Test
    void findActiveByTokenHash_shouldReturnEmpty_whenTokenIsExpired() {
        var tokenHash = "expired-token-hash";
        createRegistrationToken(tokenHash, false, ZonedDateTime.now().minusDays(1));

        var result = userRegistrationService.findActiveByTokenHash(tokenHash);

        assertThat(result).isEmpty();
    }

    @Test
    void findActiveByToken_shouldReturnToken_whenTokenIsActive() {
        var token = "raw-registration-token";
        var tokenHash = "hashed-registration-token";
        var registrationToken = createRegistrationToken(tokenHash, false, ZonedDateTime.now().plusDays(1));
        when(hashService.hash(token)).thenReturn(tokenHash);

        var result = userRegistrationService.findActiveByToken(token);

        assertThat(result)
                .isPresent()
                .get()
                .extracting(UserRegistrationToken::getId)
                .isEqualTo(registrationToken.getId());
    }

    @Test
    void getActiveByTokenHashOrThrow_shouldReturnToken_whenTokenIsActive() {
        var tokenHash = "active-token-hash";
        var registrationToken = createRegistrationToken(tokenHash, false, ZonedDateTime.now().plusDays(1));

        var result = userRegistrationService.getActiveByTokenHashOrThrow(tokenHash);

        assertThat(result.getId()).isEqualTo(registrationToken.getId());
    }

    @Test
    void getActiveByTokenHashOrThrow_shouldThrowValidationException_whenTokenIsInvalid() {
        var tokenHash = "missing-token-hash";

        assertThatThrownBy(() -> userRegistrationService.getActiveByTokenHashOrThrow(tokenHash))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void getActiveByTokenOrThrow_shouldReturnToken_whenTokenIsActive() {
        var token = "raw-registration-token";
        var tokenHash = "hashed-registration-token";
        var registrationToken = createRegistrationToken(tokenHash, false, ZonedDateTime.now().plusDays(1));
        when(hashService.hash(token)).thenReturn(tokenHash);

        var result = userRegistrationService.getActiveByTokenOrThrow(token);

        assertThat(result.getId()).isEqualTo(registrationToken.getId());
    }

    @Test
    void getActiveByTokenOrThrow_shouldThrowValidationException_whenTokenIsInvalid() {
        var token = "invalid-token";
        var tokenHash = "invalid-token-hash";
        when(hashService.hash(token)).thenReturn(tokenHash);

        assertThatThrownBy(() -> userRegistrationService.getActiveByTokenOrThrow(token))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void existsActiveByTokenHash_shouldReturnTrue_whenTokenIsActive() {
        var tokenHash = "active-token-hash";
        createRegistrationToken(tokenHash, false, ZonedDateTime.now().plusDays(1));

        var result = userRegistrationService.existsActiveByTokenHash(tokenHash);

        assertThat(result).isTrue();
    }

    @Test
    void existsActiveByTokenHash_shouldReturnFalse_whenTokenIsUsed() {
        var tokenHash = "used-token-hash";
        createRegistrationToken(tokenHash, true, ZonedDateTime.now().plusDays(1));

        var result = userRegistrationService.existsActiveByTokenHash(tokenHash);

        assertThat(result).isFalse();
    }

    @Test
    void existsActiveByTokenHash_shouldReturnFalse_whenTokenIsExpired() {
        var tokenHash = "expired-token-hash";
        createRegistrationToken(tokenHash, false, ZonedDateTime.now().minusDays(1));

        var result = userRegistrationService.existsActiveByTokenHash(tokenHash);

        assertThat(result).isFalse();
    }

    @Test
    void createToken_shouldSaveToken_whenCalled() {
        var tokenHash = "new-token-hash";
        var beforeCreation = ZonedDateTime.now();

        var result = userRegistrationService.createToken(userAuth, tokenHash);

        entityManager.flush();
        entityManager.clear();

        var savedToken = userRegistrationTokenRepository.findById(result.getId());

        assertThat(savedToken).isPresent();
        assertThat(savedToken.get().getTokenHash()).isEqualTo(tokenHash);
        assertThat(savedToken.get().getUserAuth().getId()).isEqualTo(userAuth.getId());
        assertThat(savedToken.get().getUsed()).isFalse();
        assertThat(savedToken.get().getExpiresAt())
                .isAfter(beforeCreation.plusHours(23))
                .isBefore(beforeCreation.plusHours(25));
    }

    @Test
    void registerUser_shouldEnableAuthAndInvalidateActiveTokens_whenTokenIsValid() {
        var rawToken = "registration-token";
        var tokenHash = "registration-token-hash";
        var password = "new-user-password";
        var registrationToken = createRegistrationToken(tokenHash, false, ZonedDateTime.now().plusDays(1));
        var anotherActiveToken = createRegistrationToken("another-active-token-hash",
                false, ZonedDateTime.now().plusDays(1));
        var expiredToken = createRegistrationToken("expired-token-hash",
                false, ZonedDateTime.now().minusDays(1));
        var userId = userAuth.getUserId();
        var registrationTokenId = registrationToken.getId();
        var anotherActiveTokenId = anotherActiveToken.getId();
        var expiredTokenId = expiredToken.getId();

        when(hashService.hash(rawToken)).thenReturn(tokenHash);

        var userRegistrationDto = UserRegistrationDto.builder()
                .token(rawToken)
                .password(password)
                .build();

        var result = userRegistrationService.registerUser(userRegistrationDto);

        entityManager.flush();
        entityManager.clear();

        var savedUserAuth = userAuthRepository.findByUserId(userId);
        var savedRegistrationToken = userRegistrationTokenRepository.findById(registrationTokenId);
        var savedAnotherActiveToken = userRegistrationTokenRepository.findById(anotherActiveTokenId);
        var savedExpiredToken = userRegistrationTokenRepository.findById(expiredTokenId);

        assertThat(result.getId()).isEqualTo(userAuth.getId());
        assertThat(result.getAuthEnabled()).isTrue();
        assertThat(passwordEncoder.matches(password, result.getPassword())).isTrue();

        assertThat(savedUserAuth)
                .isPresent()
                .get()
                .extracting(UserAuth::getAuthEnabled)
                .isEqualTo(true);

        assertThat(savedRegistrationToken)
                .isPresent()
                .get()
                .extracting(UserRegistrationToken::getUsed)
                .isEqualTo(true);

        assertThat(savedAnotherActiveToken)
                .isPresent()
                .get()
                .extracting(UserRegistrationToken::getUsed)
                .isEqualTo(true);

        assertThat(savedExpiredToken)
                .isPresent()
                .get()
                .extracting(UserRegistrationToken::getUsed)
                .isEqualTo(false);
    }

    @Test
    void registerUser_shouldThrowValidationException_whenTokenIsInvalid() {
        var rawToken = "invalid-token";
        var tokenHash = "invalid-token-hash";
        when(hashService.hash(rawToken)).thenReturn(tokenHash);

        var userRegistrationDto = UserRegistrationDto.builder()
                .token(rawToken)
                .password("new-user-password")
                .build();

        assertThatThrownBy(() -> userRegistrationService.registerUser(userRegistrationDto))
                .isInstanceOf(ValidationException.class);

        entityManager.flush();
        entityManager.clear();

        var savedUserAuth = userAuthRepository.findByUserId(userAuth.getUserId());

        assertThat(savedUserAuth)
                .isPresent()
                .get()
                .extracting(UserAuth::getAuthEnabled)
                .isEqualTo(false);
    }

    @Test
    void registerUser_shouldThrowValidationExceptionAndKeepAuthDisabled_whenUserWasDeletedAfterInvitation() {
        var rawToken = "deleted-user-registration-token";
        var tokenHash = "deleted-user-registration-token-hash";
        createRegistrationToken(tokenHash, false, ZonedDateTime.now().plusDays(1));
        when(hashService.hash(rawToken)).thenReturn(tokenHash);
        userAuthService.updateUserInfo(UserUpdateDto.builder()
                .id(userAuth.getUserId())
                .email(userAuth.getEmail())
                .deleted(true)
                .build());
        entityManager.flush();
        entityManager.clear();
        var userRegistrationDto = UserRegistrationDto.builder()
                .token(rawToken)
                .password("new-user-password")
                .build();

        assertThatThrownBy(() -> userRegistrationService.registerUser(userRegistrationDto))
                .isInstanceOf(ValidationException.class);

        entityManager.flush();
        entityManager.clear();

        assertThat(userAuthRepository.findByUserId(userAuth.getUserId()).orElseThrow().getAuthEnabled()).isFalse();
    }

    @Test
    void registerUser_shouldThrowValidationExceptionAndKeepAuthDisabled_whenAuthWasDisabledAfterInvitation() {
        var rawToken = "disabled-user-registration-token";
        var tokenHash = "disabled-user-registration-token-hash";
        createRegistrationToken(tokenHash, false, ZonedDateTime.now().plusDays(1));
        when(hashService.hash(rawToken)).thenReturn(tokenHash);
        userAuthService.update(UserCredentialsDto.builder()
                .userId(userAuth.getUserId())
                .authEnabled(false)
                .build());
        entityManager.flush();
        entityManager.clear();
        var userRegistrationDto = UserRegistrationDto.builder()
                .token(rawToken)
                .password("new-user-password")
                .build();

        assertThatThrownBy(() -> userRegistrationService.registerUser(userRegistrationDto))
                .isInstanceOf(ValidationException.class);

        entityManager.flush();
        entityManager.clear();

        assertThat(userAuthRepository.findByUserId(userAuth.getUserId()).orElseThrow().getAuthEnabled()).isFalse();
    }

    private UserRegistrationToken createRegistrationToken(String tokenHash, boolean used, ZonedDateTime expiresAt) {
        return userRegistrationTokenRepository.save(
                UserRegistrationToken.builder()
                        .userAuth(userAuth)
                        .tokenHash(tokenHash)
                        .expiresAt(expiresAt)
                        .used(used)
                        .build()
        );
    }
}
