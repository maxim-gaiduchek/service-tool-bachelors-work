package ust.servicetool.service.security.domain.auth.strategy.registration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.domain.UserRegistrationType;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.exception.code.UserAuthExceptionCode;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.registration.UserRegistrationToken;
import ust.servicetool.service.security.domain.registration.repository.UserRegistrationTokenRepository;
import ust.servicetool.service.security.domain.service.HashService;
import ust.servicetool.service.security.notification.service.NotificationService;

import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.security.domain.auth.datafactory.UserAuthTestData.createTestUserAuth;

class UserRegistrationByUserStrategyIT extends AbstractIntegrationTest {

    @Autowired
    private UserRegistrationByUserStrategy userRegistrationByUserStrategy;
    @Autowired
    private UserAuthRepository userAuthRepository;
    @Autowired
    private UserRegistrationTokenRepository userRegistrationTokenRepository;

    @MockitoBean
    private NotificationService notificationService;
    @MockitoBean
    private HashService hashService;

    @PersistenceContext
    private EntityManager entityManager;

    private UserAuth firstUserAuth;
    private UserAuth secondUserAuth;
    private UserAuth thirdUserAuth;

    @BeforeEach
    void setUp() {
        userRegistrationTokenRepository.deleteAll();
        userAuthRepository.deleteAll();

        firstUserAuth = userAuthRepository.save(createTestUserAuth(1, true));
        secondUserAuth = userAuthRepository.save(createTestUserAuth(2, false));
        thirdUserAuth = userAuthRepository.save(createTestUserAuth(3, true));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void createAndSaveUserAuth_shouldCreateDisabledUserAuthAndRegistrationToken_whenCredentialsAreValid() {
        var userId = generateUnusedUserId();
        var login = "new-user";
        var email = "new-user@example.com";
        var tokenHash = "token-hash";

        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login(login)
                .email(email)
                .build();

        when(hashService.hash(anyString())).thenReturn(tokenHash);

        var result = userRegistrationByUserStrategy.createAndSaveUserAuth(userCredentialsDto);

        entityManager.flush();
        entityManager.clear();

        var savedUserAuth = userAuthRepository.findByUserId(userId);

        assertThat(savedUserAuth).isPresent();
        assertThat(savedUserAuth.get().getId()).isEqualTo(result.getId());
        assertThat(savedUserAuth.get().getLogin()).isEqualTo(login);
        assertThat(savedUserAuth.get().getEmail()).isEqualTo(email);
        assertThat(savedUserAuth.get().getPassword()).isNull();
        assertThat(savedUserAuth.get().getAuthEnabled()).isFalse();

        assertThat(userRegistrationTokenRepository.findAll()).hasSize(1);

        verify(notificationService).sendRegistrationLink(any());
    }

    @Test
    void createAndSaveUserAuth_shouldThrowValidationException_whenLoginAlreadyExists() {
        var userId = generateUnusedUserId();
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login(firstUserAuth.getLogin())
                .email("new-user@example.com")
                .build();

        assertThatThrownBy(() -> userRegistrationByUserStrategy.createAndSaveUserAuth(userCredentialsDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserAuthExceptionCode.LOGIN_ALREADY_EXISTS);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
        assertThat(userRegistrationTokenRepository.findAll()).isEmpty();
        verifyNoInteractions(notificationService);
    }

    @Test
    void createAndSaveUserAuth_shouldThrowValidationException_whenEmailAlreadyExists() {
        var userId = generateUnusedUserId();
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login("new-user")
                .email(firstUserAuth.getEmail())
                .build();

        assertThatThrownBy(() -> userRegistrationByUserStrategy.createAndSaveUserAuth(userCredentialsDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserAuthExceptionCode.EMAIL_ALREADY_EXISTS);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
        assertThat(userRegistrationTokenRepository.findAll()).isEmpty();
        verifyNoInteractions(notificationService);
    }

    @Test
    void createAndSaveUserAuth_shouldGenerateNewToken_whenTokenHashAlreadyExists() {
        var userId = generateUnusedUserId();
        var existingTokenHash = "existing-token-hash";
        var newTokenHash = "new-token-hash";

        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login("new-user")
                .email("new-user@example.com")
                .build();

        var existingUserAuth = userAuthRepository.save(createTestUserAuth(4, false));
        var existingToken = UserRegistrationToken.builder()
                .tokenHash(existingTokenHash)
                .expiresAt(ZonedDateTime.now().plusDays(1))
                .used(false)
                .userAuth(existingUserAuth)
                .build();

        userRegistrationTokenRepository.save(existingToken);
        entityManager.flush();

        when(hashService.hash(anyString())).thenReturn(existingTokenHash, newTokenHash);

        var result = userRegistrationByUserStrategy.createAndSaveUserAuth(userCredentialsDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(userRegistrationTokenRepository.findAll())
                .hasSize(2)
                .extracting(UserRegistrationToken::getTokenHash)
                .contains(existingTokenHash, newTokenHash);

        verify(hashService, times(2)).hash(anyString());
        verify(notificationService).sendRegistrationLink(any());
    }

    @Test
    void getRegistrationType_shouldReturnUserRegistration() {
        assertThat(userRegistrationByUserStrategy.getRegistrationType())
                .isEqualTo(UserRegistrationType.USER_REGISTRATION);
    }

    private long generateUnusedUserId() {
        return GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
    }
}
