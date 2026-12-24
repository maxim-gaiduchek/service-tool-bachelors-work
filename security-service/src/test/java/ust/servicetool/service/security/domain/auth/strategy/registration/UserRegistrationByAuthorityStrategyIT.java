package ust.servicetool.service.security.domain.auth.strategy.registration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.exception.code.UserAuthExceptionCode;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.auth.utils.UserAuthUtilsService;
import ust.servicetool.service.security.notification.service.NotificationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static ust.servicetool.service.security.domain.auth.datafactory.UserAuthTestData.createTestUserAuth;

class UserRegistrationByAuthorityStrategyIT extends AbstractIntegrationTest {

    @Autowired
    private UserRegistrationByAuthorityStrategy userRegistrationByAuthorityStrategy;
    @Autowired
    private UserAuthRepository userAuthRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserAuthUtilsService userAuthUtilsService;

    @MockitoBean
    private NotificationService notificationService;

    @PersistenceContext
    private EntityManager entityManager;

    private UserAuth firstUserAuth;
    private UserAuth secondUserAuth;
    private UserAuth thirdUserAuth;

    @BeforeEach
    void setUp() {
        userAuthRepository.deleteAll();

        firstUserAuth = userAuthRepository.save(createTestUserAuth(1, true));
        secondUserAuth = userAuthRepository.save(createTestUserAuth(2, false));
        thirdUserAuth = userAuthRepository.save(createTestUserAuth(3, true));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void createAndSaveUserAuth_shouldCreateUserAuthAndSendCredentials_whenPasswordIsProvided() {
        var userId = generateUnusedUserId();
        var login = "new-user";
        var email = "new-user@example.com";
        var password = "test-password";
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login(login)
                .email(email)
                .password(password)
                .generatePassword(false)
                .build();

        var result = userRegistrationByAuthorityStrategy.createAndSaveUserAuth(userCredentialsDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getLogin()).isEqualTo(login);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getAuthEnabled()).isTrue();
        assertThat(passwordEncoder.matches(password, result.getPassword())).isTrue();

        var savedUserAuth = userAuthRepository.findByUserId(userId);

        assertThat(savedUserAuth)
                .isPresent()
                .get()
                .satisfies(userAuth -> {
                    assertThat(userAuth.getLogin()).isEqualTo(login);
                    assertThat(userAuth.getEmail()).isEqualTo(email);
                    assertThat(userAuth.getAuthEnabled()).isTrue();
                    assertThat(passwordEncoder.matches(password, userAuth.getPassword())).isTrue();
                });

        verify(notificationService).sendCredentials(any());
    }

    @Test
    void createAndSaveUserAuth_shouldCreateUserAuthWithGeneratedPasswordAndSendCredentials_whenPasswordGenerationIsEnabled() {
        var userId = generateUnusedUserId();
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login("generated-password-user")
                .email("generated-password-user@example.com")
                .generatePassword(true)
                .build();

        var result = userRegistrationByAuthorityStrategy.createAndSaveUserAuth(userCredentialsDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getAuthEnabled()).isTrue();
        assertThat(result.getPassword()).isNotBlank();
        assertThat(passwordEncoder.upgradeEncoding(result.getPassword())).isFalse();

        assertThat(userAuthRepository.findByUserId(userId))
                .isPresent()
                .get()
                .satisfies(userAuth -> {
                    assertThat(userAuth.getPassword()).isNotBlank();
                    assertThat(userAuth.getAuthEnabled()).isTrue();
                });

        verify(notificationService).sendCredentials(any());
    }

    @Test
    void createAndSaveUserAuth_shouldThrowValidationException_whenLoginIsNull() {
        var userId = generateUnusedUserId();
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login(null)
                .email("new-user@example.com")
                .password("test-password")
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> userRegistrationByAuthorityStrategy.createAndSaveUserAuth(userCredentialsDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserAuthExceptionCode.LOGIN_OR_PASSWORD_ARE_EMPTY);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
        verifyNoInteractions(notificationService);
    }

    @Test
    void createAndSaveUserAuth_shouldThrowValidationException_whenPasswordIsMissingAndGenerationIsDisabled() {
        var userId = generateUnusedUserId();
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login("new-user")
                .email("new-user@example.com")
                .password(null)
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> userRegistrationByAuthorityStrategy.createAndSaveUserAuth(userCredentialsDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserAuthExceptionCode.LOGIN_OR_PASSWORD_ARE_EMPTY);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
        verifyNoInteractions(notificationService);
    }

    @Test
    void createAndSaveUserAuth_shouldThrowValidationException_whenLoginAlreadyExists() {
        var userId = generateUnusedUserId();
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login(firstUserAuth.getLogin())
                .email("new-user@example.com")
                .password("test-password")
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> userRegistrationByAuthorityStrategy.createAndSaveUserAuth(userCredentialsDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserAuthExceptionCode.LOGIN_ALREADY_EXISTS);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
        verifyNoInteractions(notificationService);
    }

    @Test
    void createAndSaveUserAuth_shouldThrowValidationException_whenEmailAlreadyExists() {
        var userId = generateUnusedUserId();
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .login("new-user")
                .email(firstUserAuth.getEmail())
                .password("test-password")
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> userRegistrationByAuthorityStrategy.createAndSaveUserAuth(userCredentialsDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserAuthExceptionCode.EMAIL_ALREADY_EXISTS);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
        verifyNoInteractions(notificationService);
    }

    @Test
    void getRegistrationType_shouldReturnAuthorityRegistration() {
        var result = userRegistrationByAuthorityStrategy.getRegistrationType();

        assertThat(result).isEqualTo(ust.servicetool.common.security.domain.UserRegistrationType.AUTHORITY_REGISTRATION);
    }

    private Long generateUnusedUserId() {
        return GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
    }
}
