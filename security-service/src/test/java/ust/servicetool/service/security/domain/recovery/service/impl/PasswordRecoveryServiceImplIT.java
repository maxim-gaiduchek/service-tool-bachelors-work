package ust.servicetool.service.security.domain.recovery.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendPasswordRecoveryEmailRequestDto;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.service.RefreshSessionService;
import ust.servicetool.service.security.domain.recovery.PasswordRecoveryToken;
import ust.servicetool.service.security.domain.recovery.dto.PasswordRecoveryPasswordDto;
import ust.servicetool.service.security.domain.recovery.dto.PasswordRecoveryRequestDto;
import ust.servicetool.service.security.domain.recovery.repository.PasswordRecoveryTokenRepository;
import ust.servicetool.service.security.domain.service.HashService;
import ust.servicetool.service.security.notification.service.NotificationService;

import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static ust.servicetool.service.security.domain.auth.datafactory.UserAuthTestData.createTestUserAuth;

class PasswordRecoveryServiceImplIT extends AbstractIntegrationTest {

    private static final String FIRST_TOKEN = "first-recovery-token";
    private static final String SECOND_TOKEN = "second-recovery-token";
    private static final String THIRD_TOKEN = "third-recovery-token";
    private static final String NEW_PASSWORD = "NewSecurePassword123!";

    @Autowired
    private PasswordRecoveryServiceImpl passwordRecoveryService;
    @MockitoSpyBean
    private PasswordRecoveryTokenRepository passwordRecoveryTokenRepository;
    @Autowired
    private UserAuthRepository userAuthRepository;
    @Autowired
    private HashService hashService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private NotificationService notificationService;
    @MockitoBean
    private RefreshSessionService refreshSessionService;

    @PersistenceContext
    private EntityManager entityManager;

    private UserAuth firstUserAuth;
    private UserAuth secondUserAuth;

    @BeforeEach
    void setUp() {
        passwordRecoveryTokenRepository.deleteAll();
        userAuthRepository.deleteAll();

        firstUserAuth = userAuthRepository.save(createTestUserAuth(1, true));
        secondUserAuth = userAuthRepository.save(createTestUserAuth(2, true));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void existsActiveByToken_shouldReturnTrue_whenTokenIsActive() {
        saveRecoveryToken(firstUserAuth, FIRST_TOKEN, ZonedDateTime.now().plusDays(1), false);

        assertThat(passwordRecoveryService.existsActiveByToken(FIRST_TOKEN)).isTrue();
    }

    @Test
    void existsActiveByToken_shouldReturnFalse_whenTokenIsUsed() {
        saveRecoveryToken(firstUserAuth, FIRST_TOKEN, ZonedDateTime.now().plusDays(1), true);

        assertThat(passwordRecoveryService.existsActiveByToken(FIRST_TOKEN)).isFalse();
    }

    @Test
    void existsActiveByToken_shouldReturnFalse_whenTokenIsExpired() {
        saveRecoveryToken(firstUserAuth, FIRST_TOKEN, ZonedDateTime.now().minusDays(1), false);

        assertThat(passwordRecoveryService.existsActiveByToken(FIRST_TOKEN)).isFalse();
    }

    @Test
    void existsActiveByToken_shouldReturnFalse_whenTokenDoesNotExist() {
        assertThat(passwordRecoveryService.existsActiveByToken(FIRST_TOKEN)).isFalse();
    }

    @Test
    void createAndSendToken_shouldSaveTokenAndSendEmail_whenUserAuthIsEnabled() {
        var requestDto = PasswordRecoveryRequestDto.builder()
                .email(firstUserAuth.getEmail())
                .build();
        var before = ZonedDateTime.now().plusDays(1);

        passwordRecoveryService.createAndSendToken(requestDto);

        entityManager.flush();
        entityManager.clear();

        var savedTokens = passwordRecoveryTokenRepository.findAll();

        assertThat(savedTokens).hasSize(1);

        var savedToken = savedTokens.getFirst();

        assertThat(savedToken.getUserAuth().getId()).isEqualTo(firstUserAuth.getId());
        assertThat(savedToken.getTokenHash()).isNotBlank();
        assertThat(savedToken.getUsed()).isFalse();
        assertThat(savedToken.getExpiresAt()).isAfter(before.minusSeconds(2));
        assertThat(savedToken.getExpiresAt()).isBefore(before.plusSeconds(2));

        var captor = ArgumentCaptor.forClass(SendPasswordRecoveryEmailRequestDto.class);
        verify(notificationService).sendPasswordRecovery(captor.capture());

        assertThat(captor.getValue().getTo()).isEqualTo(firstUserAuth.getEmail());
        assertThat(captor.getValue().getToken()).isNotBlank();
        assertThat(hashService.hash(captor.getValue().getToken())).isEqualTo(savedToken.getTokenHash());
        assertThat(captor.getValue().getValidityDays()).isEqualTo(1L);
    }

    @Test
    void createAndSendToken_shouldNotCreateTokenOrSendEmail_whenRecentActiveTokenExists() {
        saveRecoveryToken(firstUserAuth, FIRST_TOKEN, ZonedDateTime.now().plusDays(1), false);
        entityManager.flush();
        entityManager.clear();
        var requestDto = PasswordRecoveryRequestDto.builder()
                .email(firstUserAuth.getEmail())
                .build();

        passwordRecoveryService.createAndSendToken(requestDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(passwordRecoveryTokenRepository.findAll()).hasSize(1);
        assertThat(passwordRecoveryService.existsActiveByToken(FIRST_TOKEN)).isTrue();
        verifyNoInteractions(notificationService);
    }

    @Test
    void createAndSendToken_shouldInvalidatePreviousTokensAndSendEmail_whenCooldownHasPassed() {
        var oldToken = saveRecoveryToken(firstUserAuth, FIRST_TOKEN, ZonedDateTime.now().plusDays(1), false);
        var otherUserToken = saveRecoveryToken(secondUserAuth, SECOND_TOKEN, ZonedDateTime.now().plusDays(1),
                false);
        entityManager.flush();
        markTokenAsCreatedAt(oldToken.getId(), ZonedDateTime.now().minusMinutes(10));
        markTokenAsCreatedAt(otherUserToken.getId(), ZonedDateTime.now().minusMinutes(10));
        entityManager.clear();
        var requestDto = PasswordRecoveryRequestDto.builder()
                .email(firstUserAuth.getEmail())
                .build();

        passwordRecoveryService.createAndSendToken(requestDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(passwordRecoveryTokenRepository.findAll()).hasSize(3);
        assertThat(passwordRecoveryService.existsActiveByToken(FIRST_TOKEN)).isFalse();
        assertThat(passwordRecoveryService.existsActiveByToken(SECOND_TOKEN)).isTrue();
        verify(notificationService).sendPasswordRecovery(any());
    }

    @Test
    void createAndSendToken_shouldDoNothingWithoutError_whenEmailDoesNotExist() {
        var requestDto = PasswordRecoveryRequestDto.builder()
                .email("not-existing@example.com")
                .build();

        passwordRecoveryService.createAndSendToken(requestDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(passwordRecoveryTokenRepository.findAll()).isEmpty();
        verifyNoInteractions(notificationService);
    }

    @Test
    void createAndSendToken_shouldDoNothingWithoutError_whenUserAuthIsDisabled() {
        var disabledUserAuth = userAuthRepository.save(createTestUserAuth(3, false));
        entityManager.flush();
        entityManager.clear();
        var requestDto = PasswordRecoveryRequestDto.builder()
                .email(disabledUserAuth.getEmail())
                .build();

        passwordRecoveryService.createAndSendToken(requestDto);

        entityManager.flush();
        entityManager.clear();

        assertThat(passwordRecoveryTokenRepository.findAll()).isEmpty();
        verifyNoInteractions(notificationService);
    }

    @Test
    void createAndSendToken_shouldGenerateNewToken_whenHashAlreadyExists() {
        var requestDto = PasswordRecoveryRequestDto.builder()
                .email(firstUserAuth.getEmail())
                .build();

        doReturn(true, false)
                .when(passwordRecoveryTokenRepository)
                .existsActiveByTokenHash(anyString());

        passwordRecoveryService.createAndSendToken(requestDto);

        entityManager.flush();
        entityManager.clear();

        var savedTokens = passwordRecoveryTokenRepository.findAll();

        assertThat(savedTokens).hasSize(1);
        assertThat(savedTokens.getFirst().getTokenHash()).isNotBlank();
        assertThat(savedTokens.getFirst().getUsed()).isFalse();

        verify(passwordRecoveryTokenRepository, times(2))
                .existsActiveByTokenHash(anyString());
        verify(notificationService).sendPasswordRecovery(any());
    }

    @Test
    void setNewPassword_shouldUpdatePasswordAndInvalidateTokens_whenTokenIsActive() {
        var firstToken = saveRecoveryToken(firstUserAuth, FIRST_TOKEN, ZonedDateTime.now().plusDays(1), false);
        var secondToken = saveRecoveryToken(firstUserAuth, SECOND_TOKEN, ZonedDateTime.now().plusDays(1), false);
        saveRecoveryToken(secondUserAuth, THIRD_TOKEN, ZonedDateTime.now().plusDays(1), false);

        var passwordDto = PasswordRecoveryPasswordDto.builder()
                .token(FIRST_TOKEN)
                .password(NEW_PASSWORD)
                .build();

        passwordRecoveryService.setNewPassword(passwordDto);

        entityManager.flush();
        entityManager.clear();

        var savedUserAuth = userAuthRepository.findById(firstUserAuth.getId()).orElseThrow();
        var savedFirstToken = passwordRecoveryTokenRepository.findById(firstToken.getId()).orElseThrow();
        var savedSecondToken = passwordRecoveryTokenRepository.findById(secondToken.getId()).orElseThrow();

        assertThat(savedUserAuth.getAuthEnabled()).isTrue();
        assertThat(passwordEncoder.matches(NEW_PASSWORD, savedUserAuth.getPassword())).isTrue();

        assertThat(savedFirstToken.getUsed()).isTrue();
        assertThat(savedSecondToken.getUsed()).isTrue();

        assertThat(passwordRecoveryService.existsActiveByToken(FIRST_TOKEN)).isFalse();
        assertThat(passwordRecoveryService.existsActiveByToken(SECOND_TOKEN)).isFalse();
        assertThat(passwordRecoveryService.existsActiveByToken(THIRD_TOKEN)).isTrue();

        verify(refreshSessionService).revokeAllByUserId(
                firstUserAuth.getUserId(),
                RefreshSessionRevokeReason.PASSWORD_RECOVERED
        );
    }

    @Test
    void setNewPassword_shouldThrowValidationException_whenTokenDoesNotExist() {
        var passwordDto = PasswordRecoveryPasswordDto.builder()
                .token(FIRST_TOKEN)
                .password(NEW_PASSWORD)
                .build();

        assertThatThrownBy(() -> passwordRecoveryService.setNewPassword(passwordDto))
                .isInstanceOf(ValidationException.class);

        verifyNoInteractions(refreshSessionService);
    }

    @Test
    void setNewPassword_shouldThrowValidationException_whenTokenIsExpired() {
        saveRecoveryToken(firstUserAuth, FIRST_TOKEN, ZonedDateTime.now().minusDays(1), false);

        var passwordDto = PasswordRecoveryPasswordDto.builder()
                .token(FIRST_TOKEN)
                .password(NEW_PASSWORD)
                .build();

        assertThatThrownBy(() -> passwordRecoveryService.setNewPassword(passwordDto))
                .isInstanceOf(ValidationException.class);

        verifyNoInteractions(refreshSessionService);
    }

    @Test
    void setNewPassword_shouldThrowValidationException_whenTokenIsAlreadyUsed() {
        saveRecoveryToken(firstUserAuth, FIRST_TOKEN, ZonedDateTime.now().plusDays(1), true);

        var passwordDto = PasswordRecoveryPasswordDto.builder()
                .token(FIRST_TOKEN)
                .password(NEW_PASSWORD)
                .build();

        assertThatThrownBy(() -> passwordRecoveryService.setNewPassword(passwordDto))
                .isInstanceOf(ValidationException.class);

        verifyNoInteractions(refreshSessionService);
    }

    @Test
    void setNewPassword_shouldThrowValidationException_whenUserAuthIsDisabled() {
        var disabledUserAuth = userAuthRepository.save(createTestUserAuth(3, false));
        saveRecoveryToken(disabledUserAuth, FIRST_TOKEN, ZonedDateTime.now().plusDays(1), false);

        var passwordDto = PasswordRecoveryPasswordDto.builder()
                .token(FIRST_TOKEN)
                .password(NEW_PASSWORD)
                .build();

        assertThatThrownBy(() -> passwordRecoveryService.setNewPassword(passwordDto))
                .isInstanceOf(ValidationException.class);

        verifyNoInteractions(refreshSessionService);
    }

    private void markTokenAsCreatedAt(Long tokenId, ZonedDateTime createdAt) {
        entityManager.createQuery("update PasswordRecoveryToken prt set prt.createdAt = :createdAt where prt.id = :id")
                .setParameter("createdAt", createdAt)
                .setParameter("id", tokenId)
                .executeUpdate();
    }

    private PasswordRecoveryToken saveRecoveryToken(UserAuth userAuth, String token, ZonedDateTime expiresAt,
                                                    boolean used) {
        var recoveryToken = PasswordRecoveryToken.builder()
                .userAuth(userAuth)
                .tokenHash(hashService.hash(token))
                .expiresAt(expiresAt)
                .used(used)
                .build();
        return passwordRecoveryTokenRepository.save(recoveryToken);
    }
}
