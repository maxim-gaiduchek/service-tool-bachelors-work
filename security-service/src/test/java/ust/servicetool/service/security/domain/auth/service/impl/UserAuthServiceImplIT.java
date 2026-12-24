package ust.servicetool.service.security.domain.auth.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.domain.UserRegistrationType;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.repository.RefreshSessionRepository;
import ust.servicetool.service.security.domain.jwt.repository.RefreshTokenRepository;
import ust.servicetool.service.security.domain.jwt.service.RefreshSessionService;
import ust.servicetool.service.security.domain.recovery.repository.PasswordRecoveryTokenRepository;
import ust.servicetool.service.security.domain.registration.repository.UserRegistrationTokenRepository;
import ust.servicetool.service.security.notification.service.NotificationService;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.security.domain.auth.datafactory.UserAuthTestData.createTestUserAuth;

class UserAuthServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private UserAuthServiceImpl userAuthService;
    @Autowired
    private UserAuthRepository userAuthRepository;
    @Autowired
    private RefreshSessionRepository refreshSessionRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private UserRegistrationTokenRepository userRegistrationTokenRepository;
    @Autowired
    private PasswordRecoveryTokenRepository passwordRecoveryTokenRepository;
    @Autowired
    private RefreshSessionService refreshSessionService;

    @MockitoBean
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AmqpService amqpService;
    @MockitoBean
    private NotificationService notificationService;

    @PersistenceContext
    private EntityManager entityManager;

    private UserAuth firstUserAuth;
    private UserAuth secondUserAuth;
    private UserAuth thirdUserAuth;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        refreshSessionRepository.deleteAll();
        userRegistrationTokenRepository.deleteAll();
        passwordRecoveryTokenRepository.deleteAll();
        userAuthRepository.deleteAll();

        firstUserAuth = userAuthRepository.save(createTestUserAuth(1, true));
        secondUserAuth = userAuthRepository.save(createTestUserAuth(2, false));
        thirdUserAuth = userAuthRepository.save(createTestUserAuth(3, true));

        entityManager.flush();
        entityManager.clear();
    }

    @AfterEach
    void tearDown() {
        refreshTokenRepository.deleteAll();
        refreshSessionRepository.deleteAll();
        userRegistrationTokenRepository.deleteAll();
        passwordRecoveryTokenRepository.deleteAll();
        userAuthRepository.deleteAll();

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findByUserId_shouldReturnUserAuth_whenUserAuthExists() {
        var result = userAuthService.findByUserId(firstUserAuth.getUserId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(UserAuth::getId)
                .isEqualTo(firstUserAuth.getId());
    }

    @Test
    void findByUserId_shouldReturnEmpty_whenUserAuthDoesNotExist() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );

        var result = userAuthService.findByUserId(userId);

        assertThat(result).isEmpty();
    }

    @Test
    void findByUserIdAndAuthEnabled_shouldReturnUserAuth_whenAuthIsEnabled() {
        var result = userAuthService.findByUserIdAndAuthEnabled(firstUserAuth.getUserId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(UserAuth::getId)
                .isEqualTo(firstUserAuth.getId());
    }

    @Test
    void findByUserIdAndAuthEnabled_shouldReturnEmpty_whenAuthIsDisabled() {
        var result = userAuthService.findByUserIdAndAuthEnabled(secondUserAuth.getUserId());

        assertThat(result).isEmpty();
    }

    @Test
    void findByLoginAndAuthEnabled_shouldReturnUserAuth_whenAuthIsEnabled() {
        var result = userAuthService.findByLoginAndAuthEnabled(firstUserAuth.getLogin());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(UserAuth::getId)
                .isEqualTo(firstUserAuth.getId());
    }

    @Test
    void findByLoginAndAuthEnabled_shouldReturnEmpty_whenAuthIsDisabled() {
        var result = userAuthService.findByLoginAndAuthEnabled(secondUserAuth.getLogin());

        assertThat(result).isEmpty();
    }

    @Test
    void findByEmailAndAuthEnabled_shouldReturnUserAuth_whenAuthIsEnabled() {
        var result = userAuthService.findByEmailAndAuthEnabled(firstUserAuth.getEmail());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(UserAuth::getId)
                .isEqualTo(firstUserAuth.getId());
    }

    @Test
    void findByEmailAndAuthEnabled_shouldReturnEmpty_whenAuthIsDisabled() {
        var result = userAuthService.findByEmailAndAuthEnabled(secondUserAuth.getEmail());

        assertThat(result).isEmpty();
    }

    @Test
    void getByUserIdOrThrow_shouldReturnUserAuth_whenUserAuthExists() {
        var result = userAuthService.getByUserIdOrThrow(firstUserAuth.getUserId());

        assertThat(result.getId()).isEqualTo(firstUserAuth.getId());
    }

    @Test
    void getByUserIdOrThrow_shouldThrowEntityNotFoundException_whenUserAuthDoesNotExist() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );

        assertThatThrownBy(() -> userAuthService.getByUserIdOrThrow(userId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getByEmailAndAuthEnabledOrThrow_shouldReturnUserAuth_whenUserAuthExists() {
        var result = userAuthService.getByEmailAndAuthEnabledOrThrow(firstUserAuth.getEmail());

        assertThat(result.getId()).isEqualTo(firstUserAuth.getId());
    }

    @Test
    void getByEmailAndAuthEnabledOrThrow_shouldThrowEntityNotFoundException_whenEmailDoesNotExist() {
        var email = "missing@example.com";

        assertThatThrownBy(() -> userAuthService.getByEmailAndAuthEnabledOrThrow(email))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getByEmailAndAuthEnabledOrThrow_shouldThrowEntityNotFoundException_whenAuthIsDisabled() {
        var email = secondUserAuth.getEmail();

        assertThatThrownBy(() -> userAuthService.getByEmailAndAuthEnabledOrThrow(email))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldCreateUserAuth_whenRegistrationTypeIsAuthorityRegistration() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var rawPassword = "test-password";
        var encodedPassword = "encoded-test-password";
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .userId(userId)
                .login("new-user")
                .email("new-user@example.com")
                .password(rawPassword)
                .generatePassword(false)
                .build();
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);

        var result = userAuthService.create(userCredentialsDto);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getLogin()).isEqualTo(userCredentialsDto.getLogin());
        assertThat(result.getEmail()).isEqualTo(userCredentialsDto.getEmail());
        assertThat(result.getPassword()).isEqualTo(encodedPassword);
        assertThat(result.getAuthEnabled()).isTrue();

        var savedUserAuth = userAuthRepository.findByUserId(userId).orElseThrow();
        assertThat(savedUserAuth.getId()).isEqualTo(result.getId());

        verify(passwordEncoder).encode(rawPassword);
        verify(notificationService).sendCredentials(any());
    }

    @Test
    void create_shouldCreateUserAuthAndSendRegistrationLink_whenRegistrationTypeIsUserRegistration() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.USER_REGISTRATION)
                .userId(userId)
                .login("registration-user")
                .email("registration-user@example.com")
                .build();

        var result = userAuthService.create(userCredentialsDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getLogin()).isEqualTo(userCredentialsDto.getLogin());
        assertThat(result.getEmail()).isEqualTo(userCredentialsDto.getEmail());
        assertThat(result.getPassword()).isNull();
        assertThat(result.getAuthEnabled()).isFalse();

        assertThat(userAuthRepository.findByUserId(userId))
                .isPresent()
                .get()
                .extracting(UserAuth::getId)
                .isEqualTo(result.getId());

        assertThat(userRegistrationTokenRepository.findAll())
                .hasSize(1)
                .allSatisfy(token -> {
                    assertThat(token.getUserAuth().getId()).isEqualTo(result.getId());
                    assertThat(token.getTokenHash()).isNotBlank();
                    assertThat(token.getUsed()).isFalse();
                    assertThat(token.getExpiresAt()).isAfter(ZonedDateTime.now());
                });

        verify(notificationService).sendRegistrationLink(any());
    }

    @Test
    void create_shouldReturnNull_whenRegistrationTypeIsNull() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(null)
                .userId(userId)
                .login("new-user")
                .email("new-user@example.com")
                .build();

        var result = userAuthService.create(userCredentialsDto);

        assertThat(result).isNull();
        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
        verifyNoInteractions(passwordEncoder, notificationService);
    }

    @Test
    void create_shouldCreateUserRegistrationTokenAndSendRegistrationLink_whenRegistrationTypeIsUserRegistration() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.USER_REGISTRATION)
                .userId(userId)
                .login("registration-user")
                .email("registration-user@example.com")
                .build();

        var result = userAuthService.create(userCredentialsDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getPassword()).isNull();
        assertThat(result.getAuthEnabled()).isFalse();

        var registrationTokens = userRegistrationTokenRepository.findAll();

        assertThat(registrationTokens)
                .hasSize(1)
                .allSatisfy(token -> {
                    assertThat(token.getUserAuth().getId()).isEqualTo(result.getId());
                    assertThat(token.getTokenHash()).isNotBlank();
                    assertThat(token.getUsed()).isFalse();
                    assertThat(token.getExpiresAt()).isAfter(ZonedDateTime.now());
                });

        verify(notificationService).sendRegistrationLink(any());
    }

    @Test
    void create_shouldThrowValidationException_whenCredentialsAreIncomplete() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .userId(userId)
                .login("new-user")
                .email("new-user@example.com")
                .password(null)
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> userAuthService.create(userCredentialsDto))
                .isInstanceOf(ValidationException.class);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
    }

    @Test
    void create_shouldThrowException_whenLoginAlreadyExists() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .userId(userId)
                .login(firstUserAuth.getLogin())
                .email("new-user@example.com")
                .password("test-password")
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> userAuthService.create(userCredentialsDto))
                .isInstanceOf(ValidationException.class);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
    }

    @Test
    void create_shouldThrowException_whenEmailAlreadyExists() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .userId(userId)
                .login("new-user")
                .email(firstUserAuth.getEmail())
                .password("test-password")
                .generatePassword(false)
                .authEnabled(true)
                .build();

        assertThatThrownBy(() -> userAuthService.create(userCredentialsDto))
                .isInstanceOf(ValidationException.class);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
    }

    @Test
    void update_shouldUpdateUserAuth_whenUserAuthExists() {
                var userId = firstUserAuth.getUserId();
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .authEnabled(true)
                .build();

        var result = userAuthService.update(userCredentialsDto);

        assertThat(result.getId()).isEqualTo(firstUserAuth.getId());
        assertThat(result.getAuthEnabled()).isTrue();

        var savedUserAuth = userAuthRepository.findByUserId(userId).orElseThrow();
        assertThat(savedUserAuth.getAuthEnabled()).isTrue();

        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(userId)).isEmpty();
    }

    @Test
    void update_shouldRevokeSessions_whenAuthIsDisabled() {
        var userId = firstUserAuth.getUserId();
        var session = refreshSessionService.create(userId, LocalDateTime.now().plusDays(1));
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .authEnabled(false)
                .build();

        var result = userAuthService.update(userCredentialsDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(result.getAuthEnabled()).isFalse();
        assertThat(userAuthRepository.findByUserId(userId))
                .get()
                .extracting(UserAuth::getAuthEnabled)
                .isEqualTo(false);

        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(userId)).isEmpty();

        var savedSession = refreshSessionRepository.findById(session.getId()).orElseThrow();
        assertThat(savedSession.getRevokedAt()).isNotNull();
        assertThat(savedSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.USER_AUTH_DISABLED);
    }

    @Test
    void update_shouldCreateUserAuth_whenUserAuthDoesNotExist() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var rawPassword = "test-password";
        var encodedPassword = "encoded-test-password";
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .userId(userId)
                .login("created-through-update")
                .email("created-through-update@example.com")
                .password(rawPassword)
                .generatePassword(false)
                .build();
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);

        var result = userAuthService.update(userCredentialsDto);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getLogin()).isEqualTo(userCredentialsDto.getLogin());
        assertThat(result.getEmail()).isEqualTo(userCredentialsDto.getEmail());
        assertThat(result.getPassword()).isEqualTo(encodedPassword);
        assertThat(result.getAuthEnabled()).isTrue();

        assertThat(userAuthRepository.findByUserId(userId))
                .isPresent()
                .get()
                .extracting(UserAuth::getId)
                .isEqualTo(result.getId());
    }

    @Test
    void update_shouldCreateUserRegistrationTokenAndSendRegistrationLink_whenUserAuthDoesNotExist() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.USER_REGISTRATION)
                .userId(userId)
                .login("registration-user")
                .email("registration-user@example.com")
                .build();

        var result = userAuthService.update(userCredentialsDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getPassword()).isNull();
        assertThat(result.getAuthEnabled()).isFalse();

        var registrationTokens = userRegistrationTokenRepository.findAll();

        assertThat(registrationTokens)
                .hasSize(1)
                .allSatisfy(token -> {
                    assertThat(token.getUserAuth().getId()).isEqualTo(result.getId());
                    assertThat(token.getTokenHash()).isNotBlank();
                    assertThat(token.getUsed()).isFalse();
                    assertThat(token.getExpiresAt()).isAfter(ZonedDateTime.now());
                });

        verify(notificationService).sendRegistrationLink(any());
    }

    @Test
    void update_shouldSendCredentialsEmail_whenCreatingAuthorityRegistrationAndSendMailIsTrue() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var rawPassword = "test-password";
        var encodedPassword = "encoded-test-password";
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .userId(userId)
                .login("new-user")
                .email("new-user@example.com")
                .password(rawPassword)
                .generatePassword(false)
                .build();
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);

        var result = userAuthService.update(userCredentialsDto);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getPassword()).isEqualTo(encodedPassword);
        assertThat(result.getAuthEnabled()).isTrue();

        verify(notificationService).sendCredentials(any());
    }

    @Test
    void update_shouldThrowException_whenLoginAlreadyExistsForNewUserAuth() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .userId(userId)
                .login(firstUserAuth.getLogin())
                .email("new-user@example.com")
                .password("test-password")
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> userAuthService.update(userCredentialsDto))
                .isInstanceOf(ValidationException.class);

        assertThat(userAuthRepository.findByUserId(userId)).isEmpty();
    }

    @Test
    void updateUserInfo_shouldUpdateUserInfo_whenUserIsNotDeleted() {
        var userId = firstUserAuth.getUserId();
        var updatedEmail = "updated@example.com";
        var userUpdateDto = UserUpdateDto.builder()
                .id(userId)
                .email(updatedEmail)
                .deleted(false)
                .build();

        var result = userAuthService.updateUserInfo(userUpdateDto);

        assertThat(result.getEmail()).isEqualTo(updatedEmail);
        assertThat(result.getAuthEnabled()).isTrue();
        assertThat(result.getPassword()).isEqualTo(firstUserAuth.getPassword());

        var savedUserAuth = userAuthRepository.findByUserId(userId).orElseThrow();
        assertThat(savedUserAuth.getEmail()).isEqualTo(updatedEmail);
        assertThat(savedUserAuth.getAuthEnabled()).isTrue();
    }

    @Test
    void updateUserInfo_shouldDisableAuthAndRevokeSessions_whenUserIsDeleted() {
        var userId = firstUserAuth.getUserId();
        var session = refreshSessionService.create(userId, LocalDateTime.now().plusDays(1));
        var userUpdateDto = UserUpdateDto.builder()
                .id(userId)
                .email("deleted-user@example.com")
                .deleted(true)
                .build();

        var result = userAuthService.updateUserInfo(userUpdateDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(result.getEmail()).isEqualTo("deleted-user@example.com");
        assertThat(result.getAuthEnabled()).isFalse();
        assertThat(result.getPassword()).isNull();
        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(userId)).isEmpty();

        var savedSession = refreshSessionRepository.findById(session.getId()).orElseThrow();
        assertThat(savedSession.getRevokedAt()).isNotNull();
        assertThat(savedSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.USER_DELETED);
    }

    @Test
    void updateUserInfo_shouldNotRevokeSessions_whenDeletedIsNull() {
        var userId = firstUserAuth.getUserId();
        var session = refreshSessionService.create(userId, LocalDateTime.now().plusDays(1));
        var userUpdateDto = UserUpdateDto.builder()
                .id(userId)
                .email("updated@example.com")
                .deleted(null)
                .build();

        var result = userAuthService.updateUserInfo(userUpdateDto);

        assertThat(result.getEmail()).isEqualTo("updated@example.com");
        assertThat(result.getAuthEnabled()).isTrue();

        var savedSession = refreshSessionRepository.findById(session.getId()).orElseThrow();
        assertThat(savedSession.getRevokedAt()).isNull();
        assertThat(savedSession.getRevokeReason()).isNull();
    }

    @Test
    void updateUserInfo_shouldThrowEntityNotFoundException_whenUserAuthDoesNotExist() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUserAuth.getUserId(),
                secondUserAuth.getUserId(),
                thirdUserAuth.getUserId()
        );
        var userUpdateDto = UserUpdateDto.builder()
                .id(userId)
                .deleted(true)
                .build();

        assertThatThrownBy(() -> userAuthService.updateUserInfo(userUpdateDto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void enableAuth_shouldEncodePasswordSaveUserAuthAndPublishEvent_whenCalled() {
        var userId = secondUserAuth.getUserId();
        var rawPassword = "new-password";
        var encodedPassword = "encoded-new-password";
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);

        var result = userAuthService.enableAuth(secondUserAuth, rawPassword);

        assertThat(result.getAuthEnabled()).isTrue();
        assertThat(result.getPassword()).isEqualTo(encodedPassword);

        var savedUserAuth = userAuthRepository.findByUserId(userId).orElseThrow();
        assertThat(savedUserAuth.getAuthEnabled()).isTrue();
        assertThat(savedUserAuth.getPassword()).isEqualTo(encodedPassword);

        verify(passwordEncoder).encode(rawPassword);
        verify(amqpService).send(anyString(), anyString(), any(UserAuthUpdateDto.class));
    }

    @Test
    void upgradeUserPasswordEncoding_shouldThrowIllegalArgumentException_whenPasswordDoesNotMatch() {
        var userAuth = firstUserAuth;
        var rawPassword = "wrong-password";
        when(passwordEncoder.matches(rawPassword, userAuth.getPassword())).thenReturn(false);

        assertThatThrownBy(() -> userAuthService.upgradeUserPasswordEncoding(userAuth, rawPassword))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("rawPassword must match encodedPassword in userAuth");

        verify(passwordEncoder, never()).upgradeEncoding(userAuth.getPassword());
    }

    @Test
    void upgradeUserPasswordEncoding_shouldReturnUserAuth_whenEncodingDoesNotNeedUpgrade() {
        var userAuth = firstUserAuth;
        var rawPassword = "test-password";
        when(passwordEncoder.matches(rawPassword, userAuth.getPassword())).thenReturn(true);
        when(passwordEncoder.upgradeEncoding(userAuth.getPassword())).thenReturn(false);

        var result = userAuthService.upgradeUserPasswordEncoding(userAuth, rawPassword);

        assertThat(result).isSameAs(userAuth);
        assertThat(result.getPassword()).isEqualTo(firstUserAuth.getPassword());
    }

    @Test
    void upgradeUserPasswordEncoding_shouldSaveNewEncoding_whenEncodingNeedsUpgrade() {
        var userAuth = firstUserAuth;
        var userId = userAuth.getUserId();
        var rawPassword = "test-password";
        var newEncodedPassword = "new-encoded-password";
        when(passwordEncoder.matches(rawPassword, userAuth.getPassword())).thenReturn(true);
        when(passwordEncoder.upgradeEncoding(userAuth.getPassword())).thenReturn(true);
        when(passwordEncoder.encode(rawPassword)).thenReturn(newEncodedPassword);

        var result = userAuthService.upgradeUserPasswordEncoding(userAuth, rawPassword);

        assertThat(result.getPassword()).isEqualTo(newEncodedPassword);
        assertThat(userAuthRepository.findByUserId(userId))
                .get()
                .extracting(UserAuth::getPassword)
                .isEqualTo(newEncodedPassword);
    }
}
