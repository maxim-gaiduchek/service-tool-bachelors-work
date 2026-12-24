package ust.servicetool.service.security.domain.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import ust.servicetool.common.security.constant.JwtClaimsConstants;
import ust.servicetool.common.security.constant.JwtTokensConstants;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.JwtProvider;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.service.security.client.RootClient;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.RefreshToken;
import ust.servicetool.service.security.domain.jwt.dto.JwtRequestDto;
import ust.servicetool.service.security.domain.jwt.repository.RefreshSessionRepository;
import ust.servicetool.service.security.domain.jwt.repository.RefreshTokenRepository;
import ust.servicetool.service.security.domain.jwt.service.RefreshSessionService;
import ust.servicetool.service.security.domain.service.HashService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static ust.servicetool.service.security.domain.auth.datafactory.UserAuthTestData.createTestUserAuth;
import static ust.servicetool.service.security.domain.jwt.datafactory.RefreshSessionTestData.createRevokedTestRefreshSession;
import static ust.servicetool.service.security.domain.jwt.datafactory.RefreshSessionTestData.createTestRefreshSession;
import static ust.servicetool.service.security.domain.jwt.datafactory.RefreshTokenTestData.createTestRefreshToken;
import static ust.servicetool.service.security.domain.user.datafactory.UserTestData.createTestUserDto;

class AuthServiceImplIT extends AbstractIntegrationTest {

    private static final int FIRST_USER_INDEX = 1;
    private static final int SECOND_USER_INDEX = 2;
    private static final int THIRD_USER_INDEX = 3;

    private static final Long FIRST_USER_ID = 2L;
    private static final Long SECOND_USER_ID = 3L;
    private static final Long THIRD_USER_ID = 4L;
    private static final Long NOT_EXISTING_USER_ID = 999L;

    private static final String FIRST_LOGIN = "test-login-1";
    private static final String SECOND_LOGIN = "test-login-2";
    private static final String THIRD_LOGIN = "test-login-3";
    private static final String NOT_EXISTING_LOGIN = "not-existing-login";

    private static final String PASSWORD = "SecurePassword123!";
    private static final String INVALID_PASSWORD = "InvalidPassword123!";
    private static final String PLAIN_TEXT_PASSWORD = "123";

    private static final String MALFORMED_TOKEN = "malformed-refresh-token";
    private static final String BLANK_TOKEN = "   ";

    private static final Set<Role> FIRST_USER_ROLES = Set.of(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER);
    private static final Set<Role> SECOND_USER_ROLES = Set.of(Role.ROLE_COMPANY_CONTACT_PERSON);

    private static final Argon2PasswordEncoder OUTDATED_PASSWORD_ENCODER =
            new Argon2PasswordEncoder(16, 32, 1, 1 << 12, 2);

    @Value("${jwt.cookie.age.refresh}")
    private long refreshTokenExpirationSeconds;

    @Autowired
    private AuthServiceImpl authService;
    @Autowired
    private UserAuthRepository userAuthRepository;
    @Autowired
    private RefreshSessionRepository refreshSessionRepository;
    @MockitoSpyBean
    private RefreshTokenRepository refreshTokenRepository;
    @MockitoSpyBean
    private RefreshSessionService refreshSessionService;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private HashService hashService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private RootClient rootClient;

    @PersistenceContext
    private EntityManager entityManager;

    private UserAuth firstUserAuth;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        refreshSessionRepository.deleteAll();
        userAuthRepository.deleteAll();

        firstUserAuth = userAuthRepository.save(createTestUserAuth(FIRST_USER_INDEX, true,
                passwordEncoder.encode(PASSWORD)));
        userAuthRepository.save(createTestUserAuth(SECOND_USER_INDEX, true, passwordEncoder.encode(PASSWORD)));

        doReturn(createTestUserDto(FIRST_USER_ID, FIRST_USER_ROLES)).when(rootClient).getUserById(FIRST_USER_ID);
        doReturn(createTestUserDto(SECOND_USER_ID, SECOND_USER_ROLES)).when(rootClient).getUserById(SECOND_USER_ID);

        flushAndClear();
    }

    @Test
    void login_shouldCreateActiveSessionAndRefreshToken_whenCredentialsAreValid() {
        var result = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), null);

        flushAndClear();

        var sessions = refreshSessionRepository.findAll();
        var tokens = refreshTokenRepository.findAll();

        assertThat(result.getUserId()).isEqualTo(FIRST_USER_ID);
        assertThat(result.getType()).isEqualTo(JwtTokensConstants.JWT_TOKEN_TYPE);
        assertThat(sessions).hasSize(1);
        assertThat(tokens).hasSize(1);

        var session = sessions.getFirst();
        var token = tokens.getFirst();

        assertThat(session.getUserId()).isEqualTo(FIRST_USER_ID);
        assertThat(session.getRevokedAt()).isNull();
        assertThat(session.getRevokeReason()).isNull();
        assertThat(session.getExpiresAt()).isCloseTo(LocalDateTime.now().plusSeconds(refreshTokenExpirationSeconds),
                within(1, ChronoUnit.MINUTES));
        assertThat(token.getSession().getId()).isEqualTo(session.getId());
        assertThat(token.getTokenHash()).isEqualTo(hashService.hash(result.getRefreshToken()));
        assertThat(token.getExpiresAt()).isEqualTo(session.getExpiresAt());
        assertThat(token.getUsedAt()).isNull();
        assertThat(token.getRevokedAt()).isNull();
        assertThat(token.getReplacedBy()).isNull();
        verify(rootClient).getUserById(FIRST_USER_ID);
    }

    @Test
    void login_shouldReturnAccessTokenWithUserClaimsAndRolesFromRoot_whenCredentialsAreValid() {
        var result = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), null);

        var claims = jwtProvider.getAccessClaims(result.getAccessToken());

        assertThat(claims.getSubject()).isEqualTo(FIRST_LOGIN);
        assertThat(claims.get(JwtClaimsConstants.USER_ID_KEY, Long.class)).isEqualTo(FIRST_USER_ID);
        assertThat(claims.get(JwtClaimsConstants.USER_LOGIN_KEY, String.class)).isEqualTo(FIRST_LOGIN);
        assertThat(claims.get(JwtClaimsConstants.USER_ROLES_KEY, List.class))
                .containsExactlyInAnyOrder(Role.ROLE_ADMIN.name(), Role.ROLE_SERVICE_MANAGER.name());
    }

    @Test
    void login_shouldReturnRefreshTokenWithUserClaims_whenCredentialsAreValid() {
        var result = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), null);

        var claims = jwtProvider.getRefreshClaims(result.getRefreshToken());

        assertThat(claims.getSubject()).isEqualTo(FIRST_LOGIN);
        assertThat(claims.get(JwtClaimsConstants.USER_ID_KEY, Long.class)).isEqualTo(FIRST_USER_ID);
        assertThat(claims.get(JwtClaimsConstants.TOKEN_TYPE, String.class))
                .isEqualTo(JwtTokensConstants.JWT_REFRESH_TOKEN_TYPE);
    }

    @Test
    void login_shouldCreateSeparateActiveSessions_whenUserLogsInSeveralTimesWithoutRefreshToken() {
        var firstResult = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), null);
        var secondResult = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), null);

        flushAndClear();

        assertThat(secondResult.getRefreshToken()).isNotEqualTo(firstResult.getRefreshToken());
        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(FIRST_USER_ID)).hasSize(2);
        assertThat(refreshTokenRepository.findAll()).hasSize(2);
    }

    @Test
    void login_shouldCreateNewSessionWithoutRevoking_whenOldRefreshTokenIsBlank() {
        var activeSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        saveRefreshToken(activeSession, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), BLANK_TOKEN);

        flushAndClear();

        assertThat(findSession(activeSession).getRevokedAt()).isNull();
        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(FIRST_USER_ID)).hasSize(2);
    }

    @Test
    void login_shouldCreateNewSessionWithoutRevoking_whenOldRefreshTokenIsEmpty() {
        var activeSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        saveRefreshToken(activeSession, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), "");

        flushAndClear();

        assertThat(findSession(activeSession).getRevokedAt()).isNull();
        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(FIRST_USER_ID)).hasSize(2);
    }

    @Test
    void login_shouldRevokeOldSessionWithReloginReason_whenOldRefreshTokenBelongsToActiveSession() {
        var oldSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(oldSession, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        var result = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), oldToken.rawToken());

        flushAndClear();

        var revokedSession = findSession(oldSession);
        var activeSessions = refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(FIRST_USER_ID);
        var newToken = findTokenByRawToken(result.getRefreshToken());

        assertThat(revokedSession.getRevokedAt()).isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
        assertThat(revokedSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.RELOGIN);
        assertThat(activeSessions).hasSize(1);
        assertThat(activeSessions.getFirst().getId()).isNotEqualTo(oldSession.getId());
        assertThat(newToken.getSession().getId()).isEqualTo(activeSessions.getFirst().getId());
    }

    @Test
    void login_shouldNotChangeOldRefreshToken_whenOldSessionIsRevoked() {
        var oldSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(oldSession, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), oldToken.rawToken());

        flushAndClear();

        var savedOldToken = findToken(oldToken.entity());

        assertThat(savedOldToken.getUsedAt()).isNull();
        assertThat(savedOldToken.getRevokedAt()).isNull();
        assertThat(savedOldToken.getReplacedBy()).isNull();
    }

    @Test
    void login_shouldKeepOriginalRevocation_whenOldRefreshTokenBelongsToAlreadyRevokedSession() {
        var revokedAt = LocalDateTime.now().minusHours(1).truncatedTo(ChronoUnit.MICROS);
        var oldSession = saveRevokedSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1), revokedAt,
                RefreshSessionRevokeReason.LOGOUT);
        var oldToken = saveRefreshToken(oldSession, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), oldToken.rawToken());

        flushAndClear();

        var savedOldSession = findSession(oldSession);

        assertThat(savedOldSession.getRevokedAt()).isEqualTo(revokedAt);
        assertThat(savedOldSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT);
        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(FIRST_USER_ID)).hasSize(1);
    }

    @Test
    void login_shouldRevokeOldSessionWithReloginReason_whenOldSessionIsExpiredButNotRevoked() {
        var oldSession = saveSession(FIRST_USER_ID, LocalDateTime.now().minusHours(1));
        var oldToken = saveRefreshToken(oldSession, FIRST_LOGIN, LocalDateTime.now().minusHours(1));
        flushAndClear();

        authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), oldToken.rawToken());

        flushAndClear();

        var savedOldSession = findSession(oldSession);

        assertThat(savedOldSession.getRevokedAt()).isNotNull();
        assertThat(savedOldSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.RELOGIN);
    }

    @Test
    void login_shouldRevokeOldSession_whenOldRefreshTokenWasAlreadyRotated() {
        var oldSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(oldSession, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();
        authService.refresh(oldToken.rawToken());
        flushAndClear();

        authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), oldToken.rawToken());

        flushAndClear();

        var savedOldSession = findSession(oldSession);

        assertThat(savedOldSession.getRevokedAt()).isNotNull();
        assertThat(savedOldSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.RELOGIN);
    }

    @Test
    void login_shouldRevokeAnotherUsersSession_whenOldRefreshTokenBelongsToAnotherUser() {
        var anotherUserSession = saveSession(SECOND_USER_ID, LocalDateTime.now().plusDays(1));
        var anotherUserToken = saveRefreshToken(anotherUserSession, SECOND_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        var result = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), anotherUserToken.rawToken());

        flushAndClear();

        var savedAnotherUserSession = findSession(anotherUserSession);

        assertThat(result.getUserId()).isEqualTo(FIRST_USER_ID);
        assertThat(savedAnotherUserSession.getRevokedAt()).isNotNull();
        assertThat(savedAnotherUserSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.RELOGIN);
        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(FIRST_USER_ID)).hasSize(1);
    }

    @Test
    void login_shouldThrowInvalidToken_whenOldRefreshTokenIsUnknown() {
        var request = createLoginRequest(FIRST_LOGIN, PASSWORD);

        assertThatThrownBy(() -> authService.login(request, MALFORMED_TOKEN))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertThat(refreshSessionRepository.findAll()).isEmpty();
        assertThat(refreshTokenRepository.findAll()).isEmpty();
        verifyNoInteractions(rootClient);
    }

    @Test
    void login_shouldThrowInvalidLoginOrPassword_whenLoginDoesNotExist() {
        var request = createLoginRequest(NOT_EXISTING_LOGIN, PASSWORD);

        assertThatThrownBy(() -> authService.login(request, null))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD);

        assertNoSessionsCreatedAndRootNotCalled();
    }

    @Test
    void login_shouldThrowInvalidLoginOrPassword_whenPasswordIsInvalid() {
        var request = createLoginRequest(FIRST_LOGIN, INVALID_PASSWORD);

        assertThatThrownBy(() -> authService.login(request, null))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD);

        assertNoSessionsCreatedAndRootNotCalled();
    }

    @Test
    void login_shouldNotRevokeOldSession_whenPasswordIsInvalid() {
        var oldSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(oldSession, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();
        var request = createLoginRequest(FIRST_LOGIN, INVALID_PASSWORD);
        var oldRawToken = oldToken.rawToken();

        assertThatThrownBy(() -> authService.login(request, oldRawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD);

        flushAndClear();

        var savedOldSession = findSession(oldSession);

        assertThat(savedOldSession.getRevokedAt()).isNull();
        assertThat(savedOldSession.getRevokeReason()).isNull();
        assertThat(refreshSessionRepository.findAll()).hasSize(1);
    }

    @Test
    void login_shouldThrowInvalidLoginOrPassword_whenAuthIsDisabled() {
        firstUserAuth.setAuthEnabled(false);
        userAuthRepository.save(firstUserAuth);
        flushAndClear();
        var request = createLoginRequest(FIRST_LOGIN, PASSWORD);

        assertThatThrownBy(() -> authService.login(request, null))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD);

        assertNoSessionsCreatedAndRootNotCalled();
    }

    @Test
    void login_shouldThrowInvalidLoginOrPassword_whenRegistrationIsNotCompleted() {
        userAuthRepository.save(createTestUserAuth(THIRD_USER_INDEX, false));
        flushAndClear();
        var request = createLoginRequest(THIRD_LOGIN, PASSWORD);

        assertThatThrownBy(() -> authService.login(request, null))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD);

        assertNoSessionsCreatedAndRootNotCalled();
    }

    @Test
    void login_shouldThrowInvalidLoginOrPassword_whenAuthIsEnabledButPasswordIsNotSet() {
        userAuthRepository.save(createTestUserAuth(THIRD_USER_INDEX, true, null));
        flushAndClear();
        var request = createLoginRequest(THIRD_LOGIN, PASSWORD);

        assertThatThrownBy(() -> authService.login(request, null))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD);

        assertNoSessionsCreatedAndRootNotCalled();
    }

    @Test
    void login_shouldThrowInvalidLoginOrPassword_whenStoredPasswordIsNotArgon2Hash() {
        userAuthRepository.save(createTestUserAuth(THIRD_USER_INDEX, true, PLAIN_TEXT_PASSWORD));
        flushAndClear();
        var request = createLoginRequest(THIRD_LOGIN, PLAIN_TEXT_PASSWORD);

        assertThatThrownBy(() -> authService.login(request, null))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD);

        assertNoSessionsCreatedAndRootNotCalled();
    }

    @Test
    void login_shouldUpgradePasswordEncoding_whenStoredPasswordHashIsOutdated() {
        var outdatedPasswordHash = OUTDATED_PASSWORD_ENCODER.encode(PASSWORD);
        var userAuth = userAuthRepository.save(createTestUserAuth(THIRD_USER_INDEX, true, outdatedPasswordHash));
        doReturn(createTestUserDto(THIRD_USER_ID, SECOND_USER_ROLES)).when(rootClient).getUserById(THIRD_USER_ID);
        flushAndClear();

        authService.login(createLoginRequest(THIRD_LOGIN, PASSWORD), null);

        flushAndClear();

        var savedPassword = userAuthRepository.findById(userAuth.getId()).orElseThrow().getPassword();

        assertThat(passwordEncoder.upgradeEncoding(outdatedPasswordHash)).isTrue();
        assertThat(savedPassword).isNotEqualTo(outdatedPasswordHash);
        assertThat(passwordEncoder.matches(PASSWORD, savedPassword)).isTrue();
        assertThat(passwordEncoder.upgradeEncoding(savedPassword)).isFalse();
    }

    @Test
    void login_shouldSetRefreshTokenExpirationByRefreshTtl_whenSessionExpiresLater() {
        doAnswer(invocation -> refreshSessionRepository.save(createTestRefreshSession(invocation.getArgument(0),
                invocation.<LocalDateTime>getArgument(1).plusDays(1))))
                .when(refreshSessionService).create(anyLong(), any(LocalDateTime.class));

        var result = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), null);

        flushAndClear();

        var token = findTokenByRawToken(result.getRefreshToken());
        var session = refreshSessionRepository.findById(token.getSession().getId()).orElseThrow();

        assertThat(token.getExpiresAt()).isCloseTo(LocalDateTime.now().plusSeconds(refreshTokenExpirationSeconds),
                within(1, ChronoUnit.MINUTES));
        assertThat(token.getExpiresAt()).isCloseTo(session.getExpiresAt().minusDays(1), within(1, ChronoUnit.MICROS));
    }

    @Test
    void login_shouldKeepPasswordHash_whenStoredPasswordHashIsUpToDate() {
        var passwordHash = firstUserAuth.getPassword();

        authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), null);

        flushAndClear();

        assertThat(userAuthRepository.findById(firstUserAuth.getId()).orElseThrow().getPassword())
                .isEqualTo(passwordHash);
    }

    @Test
    void login_shouldThrowAndNotCreateSession_whenRootServiceFails() {
        doThrow(new IllegalStateException("root-service is unavailable")).when(rootClient).getUserById(FIRST_USER_ID);
        var request = createLoginRequest(FIRST_LOGIN, PASSWORD);

        assertThatThrownBy(() -> authService.login(request, null))
                .isInstanceOf(IllegalStateException.class);

        flushAndClear();

        assertThat(refreshSessionRepository.findAll()).isEmpty();
        assertThat(refreshTokenRepository.findAll()).isEmpty();
    }

    @Test
    void refresh_shouldRotateRefreshTokenWithinSameSession_whenTokenIsActive() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        var result = authService.refresh(oldToken.rawToken());

        flushAndClear();

        var savedOldToken = findToken(oldToken.entity());
        var newToken = findTokenByRawToken(result.getRefreshToken());
        var savedSession = findSession(session);

        assertThat(result.getUserId()).isEqualTo(FIRST_USER_ID);
        assertThat(result.getType()).isEqualTo(JwtTokensConstants.JWT_TOKEN_TYPE);
        assertThat(result.getRefreshToken()).isNotEqualTo(oldToken.rawToken());
        assertThat(savedOldToken.getUsedAt()).isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
        assertThat(savedOldToken.getReplacedBy().getId()).isEqualTo(newToken.getId());
        assertThat(newToken.getSession().getId()).isEqualTo(session.getId());
        assertThat(newToken.getUsedAt()).isNull();
        assertThat(newToken.getRevokedAt()).isNull();
        assertThat(newToken.getReplacedBy()).isNull();
        assertThat(savedSession.getRevokedAt()).isNull();
        assertThat(savedSession.getExpiresAt()).isCloseTo(session.getExpiresAt(), within(1, ChronoUnit.MICROS));
        assertThat(refreshSessionRepository.findAll()).hasSize(1);
    }

    @Test
    void refresh_shouldReturnAccessTokenWithActualRolesFromRoot_whenTokenIsActive() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        doReturn(createTestUserDto(FIRST_USER_ID, Set.of(Role.ROLE_SERVICE_COORDINATOR)))
                .when(rootClient).getUserById(FIRST_USER_ID);
        flushAndClear();

        var result = authService.refresh(oldToken.rawToken());

        var claims = jwtProvider.getAccessClaims(result.getAccessToken());

        assertThat(claims.getSubject()).isEqualTo(FIRST_LOGIN);
        assertThat(claims.get(JwtClaimsConstants.USER_ID_KEY, Long.class)).isEqualTo(FIRST_USER_ID);
        assertThat(claims.get(JwtClaimsConstants.USER_ROLES_KEY, List.class))
                .containsExactly(Role.ROLE_SERVICE_COORDINATOR.name());
    }

    @Test
    void refresh_shouldLimitNewTokenExpirationBySessionExpiration_whenSessionExpiresEarlier() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusHours(1));
        var oldToken = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusHours(1));
        flushAndClear();

        var result = authService.refresh(oldToken.rawToken());

        flushAndClear();

        assertThat(findTokenByRawToken(result.getRefreshToken()).getExpiresAt())
                .isEqualTo(findSession(session).getExpiresAt());
    }

    @Test
    void refresh_shouldSetNewTokenExpirationByRefreshTtl_whenSessionExpiresLater() {
        var sessionExpiresAt = LocalDateTime.now().plusSeconds(refreshTokenExpirationSeconds).plusDays(10);
        var session = saveSession(FIRST_USER_ID, sessionExpiresAt);
        var oldToken = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        var result = authService.refresh(oldToken.rawToken());

        flushAndClear();

        var newToken = findTokenByRawToken(result.getRefreshToken());

        assertThat(newToken.getExpiresAt()).isCloseTo(LocalDateTime.now().plusSeconds(refreshTokenExpirationSeconds),
                within(1, ChronoUnit.MINUTES));
        assertThat(newToken.getExpiresAt()).isBefore(findSession(session).getExpiresAt());
    }

    @Test
    void refresh_shouldBuildTokenChain_whenEachNewTokenIsUsedOnce() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var firstToken = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        var secondRawToken = authService.refresh(firstToken.rawToken()).getRefreshToken();
        flushAndClear();
        var thirdRawToken = authService.refresh(secondRawToken).getRefreshToken();

        flushAndClear();

        var savedFirstToken = findToken(firstToken.entity());
        var secondToken = findTokenByRawToken(secondRawToken);
        var thirdToken = findTokenByRawToken(thirdRawToken);

        assertThat(savedFirstToken.getReplacedBy().getId()).isEqualTo(secondToken.getId());
        assertThat(secondToken.getUsedAt()).isNotNull();
        assertThat(secondToken.getReplacedBy().getId()).isEqualTo(thirdToken.getId());
        assertThat(thirdToken.getUsedAt()).isNull();
        assertThat(thirdToken.getSession().getId()).isEqualTo(session.getId());
        assertThat(findSession(session).getRevokedAt()).isNull();
    }

    @Test
    void refresh_shouldRevokeSessionWithTokenReuseReason_whenUsedTokenIsReused() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();
        authService.refresh(oldToken.rawToken());
        flushAndClear();
        var oldRawToken = oldToken.rawToken();

        assertThatThrownBy(() -> authService.refresh(oldRawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        var savedSession = findSession(session);

        assertThat(savedSession.getRevokedAt()).isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
        assertThat(savedSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.TOKEN_REUSE);
        assertThat(refreshTokenRepository.findAll()).hasSize(2);
    }

    @Test
    void refresh_shouldRejectLatestToken_whenSessionWasRevokedBecauseOfTokenReuse() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();
        var latestRawToken = authService.refresh(oldToken.rawToken()).getRefreshToken();
        flushAndClear();
        var oldRawToken = oldToken.rawToken();
        assertThatThrownBy(() -> authService.refresh(oldRawToken))
                .isInstanceOf(AccessException.class);
        flushAndClear();

        assertThatThrownBy(() -> authService.refresh(latestRawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        var latestToken = findTokenByRawToken(latestRawToken);

        assertThat(latestToken.getUsedAt()).isNull();
        assertThat(latestToken.getReplacedBy()).isNull();
        assertThat(refreshTokenRepository.findAll()).hasSize(2);
    }

    @Test
    void refresh_shouldThrowTokenRequired_whenTokenIsNull() {
        assertThatThrownBy(() -> authService.refresh(null))
                .isInstanceOf(AuthorizationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.TOKEN_REQUIRED);

        verifyNoInteractions(rootClient);
    }

    @Test
    void refresh_shouldThrowTokenRequired_whenTokenIsBlank() {
        assertThatThrownBy(() -> authService.refresh(BLANK_TOKEN))
                .isInstanceOf(AuthorizationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.TOKEN_REQUIRED);

        verifyNoInteractions(rootClient);
    }

    @Test
    void refresh_shouldThrowInvalidToken_whenTokenIsMalformed() {
        assertThatThrownBy(() -> authService.refresh(MALFORMED_TOKEN))
                .isInstanceOf(AuthorizationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        verifyNoInteractions(rootClient);
    }

    @Test
    void refresh_shouldThrowInvalidToken_whenAccessTokenIsPassed() {
        var accessToken = jwtProvider.generateAccessToken(FIRST_LOGIN, FIRST_USER_ID, FIRST_USER_ROLES);

        assertThatThrownBy(() -> authService.refresh(accessToken))
                .isInstanceOf(AuthorizationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        verifyNoInteractions(rootClient);
    }

    @Test
    void refresh_shouldThrowExpiredToken_whenJwtIsExpired() {
        var createdAt = Instant.now().minusSeconds(refreshTokenExpirationSeconds).minus(1, ChronoUnit.HOURS);
        var expiredToken = jwtProvider.generateRefreshToken(FIRST_LOGIN, FIRST_USER_ID, createdAt);

        assertThatThrownBy(() -> authService.refresh(expiredToken))
                .isInstanceOf(AuthorizationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.EXPIRED_TOKEN);

        verifyNoInteractions(rootClient);
    }

    @Test
    void refresh_shouldThrowInvalidToken_whenUserAuthDoesNotExist() {
        var token = jwtProvider.generateRefreshToken(NOT_EXISTING_LOGIN, NOT_EXISTING_USER_ID);

        assertThatThrownBy(() -> authService.refresh(token))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        verifyNoInteractions(rootClient);
    }

    @Test
    void refresh_shouldThrowInvalidTokenAndKeepSessionActive_whenAuthIsDisabled() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        firstUserAuth.setAuthEnabled(false);
        userAuthRepository.save(firstUserAuth);
        flushAndClear();
        var rawToken = token.rawToken();

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertTokenNotRotated(token.entity());
        assertThat(findSession(session).getRevokedAt()).isNull();
        verifyNoInteractions(rootClient);
    }

    @Test
    void refresh_shouldThrowInvalidToken_whenSignedTokenIsNotStored() {
        var token = jwtProvider.generateRefreshToken(FIRST_LOGIN, FIRST_USER_ID);

        assertThatThrownBy(() -> authService.refresh(token))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertThat(refreshSessionRepository.findAll()).isEmpty();
        assertThat(refreshTokenRepository.findAll()).isEmpty();
    }

    @Test
    void refresh_shouldThrowInvalidTokenAndKeepRevocation_whenSessionIsRevoked() {
        var revokedAt = LocalDateTime.now().minusHours(1).truncatedTo(ChronoUnit.MICROS);
        var session = saveRevokedSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1), revokedAt,
                RefreshSessionRevokeReason.LOGOUT);
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();
        var rawToken = token.rawToken();

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        var savedSession = findSession(session);

        assertTokenNotRotated(token.entity());
        assertThat(savedSession.getRevokedAt()).isEqualTo(revokedAt);
        assertThat(savedSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT);
    }

    @Test
    void refresh_shouldNotOverrideRevokeReason_whenUsedTokenIsReusedInRevokedSession() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();
        var latestRawToken = authService.refresh(oldToken.rawToken()).getRefreshToken();
        flushAndClear();
        authService.logout(latestRawToken);
        flushAndClear();
        var oldRawToken = oldToken.rawToken();

        assertThatThrownBy(() -> authService.refresh(oldRawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertThat(findSession(session).getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT);
    }

    @Test
    void refresh_shouldThrowInvalidToken_whenSessionIsExpired() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().minusMinutes(1));
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();
        var rawToken = token.rawToken();

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertTokenNotRotated(token.entity());
        assertThat(findSession(session).getRevokedAt()).isNull();
    }

    @Test
    void refresh_shouldThrowInvalidToken_whenStoredTokenIsExpired() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().minusMinutes(1));
        flushAndClear();
        var rawToken = token.rawToken();

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertTokenNotRotated(token.entity());
        assertThat(findSession(session).getRevokedAt()).isNull();
    }

    @Test
    void refresh_shouldThrowInvalidToken_whenStoredTokenIsRevoked() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        token.entity().setRevokedAt(LocalDateTime.now().minusMinutes(1));
        refreshTokenRepository.save(token.entity());
        flushAndClear();
        var rawToken = token.rawToken();

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertTokenNotRotated(token.entity());
        assertThat(findSession(session).getRevokedAt()).isNull();
    }

    @Test
    void refresh_shouldThrowInvalidTokenAndNotRotate_whenTokenUserIdDoesNotMatchSessionOwner() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var token = saveRefreshToken(session, SECOND_LOGIN, SECOND_USER_ID, LocalDateTime.now().plusDays(1));
        flushAndClear();
        var rawToken = token.rawToken();

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertTokenNotRotated(token.entity());
        assertThat(refreshTokenRepository.findAll()).hasSize(1);
        assertThat(findSession(session).getRevokedAt()).isNull();
    }

    @Test
    void refresh_shouldThrowInvalidTokenAndNotRevokeSession_whenUsedTokenUserIdDoesNotMatchSessionOwner() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var token = saveRefreshToken(session, SECOND_LOGIN, SECOND_USER_ID, LocalDateTime.now().plusDays(1));
        token.entity().setUsedAt(LocalDateTime.now().minusMinutes(1));
        refreshTokenRepository.save(token.entity());
        flushAndClear();
        var rawToken = token.rawToken();

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        var savedSession = findSession(session);

        assertThat(savedSession.getRevokedAt()).isNull();
        assertThat(savedSession.getRevokeReason()).isNull();
    }

    @Test
    void refresh_shouldThrowInvalidTokenAndNotRotate_whenTokenDisappearsAfterSessionLock() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();
        doReturn(Optional.empty()).when(refreshTokenRepository).findByTokenHashForUpdate(token.entity().getTokenHash());
        var rawToken = token.rawToken();

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertTokenNotRotated(token.entity());
        assertThat(refreshTokenRepository.findAll()).hasSize(1);
        assertThat(findSession(session).getRevokedAt()).isNull();
    }

    @Test
    void refresh_shouldThrowAndNotRotateToken_whenRootServiceFails() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        doThrow(new IllegalStateException("root-service is unavailable")).when(rootClient).getUserById(FIRST_USER_ID);
        flushAndClear();
        var rawToken = token.rawToken();

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(IllegalStateException.class);

        flushAndClear();

        assertTokenNotRotated(token.entity());
        assertThat(refreshTokenRepository.findAll()).hasSize(1);
    }

    @Test
    void logout_shouldRevokeSessionWithLogoutReason_whenTokenBelongsToActiveSession() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.logout(token.rawToken());

        flushAndClear();

        var savedSession = findSession(session);

        assertThat(savedSession.getRevokedAt()).isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
        assertThat(savedSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT);
        assertTokenNotRotated(token.entity());
    }

    @Test
    void logout_shouldRevokeOnlyTokenSession_whenUserHasSeveralSessions() {
        var firstSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var firstToken = saveRefreshToken(firstSession, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        var secondSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        saveRefreshToken(secondSession, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.logout(firstToken.rawToken());

        flushAndClear();

        assertThat(findSession(firstSession).getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT);
        assertThat(findSession(secondSession).getRevokedAt()).isNull();
    }

    @Test
    void logout_shouldRevokeSession_whenTokenWasAlreadyRotated() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var oldToken = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();
        authService.refresh(oldToken.rawToken());
        flushAndClear();

        authService.logout(oldToken.rawToken());

        flushAndClear();

        assertThat(findSession(session).getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT);
    }

    @Test
    void logout_shouldRevokeSession_whenSessionIsExpiredButNotRevoked() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().minusHours(1));
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().minusHours(1));
        flushAndClear();

        authService.logout(token.rawToken());

        flushAndClear();

        assertThat(findSession(session).getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT);
    }

    @Test
    void logout_shouldKeepOriginalRevocation_whenSessionIsAlreadyRevoked() {
        var revokedAt = LocalDateTime.now().minusHours(1).truncatedTo(ChronoUnit.MICROS);
        var session = saveRevokedSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1), revokedAt,
                RefreshSessionRevokeReason.TOKEN_REUSE);
        var token = saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.logout(token.rawToken());

        flushAndClear();

        var savedSession = findSession(session);

        assertThat(savedSession.getRevokedAt()).isEqualTo(revokedAt);
        assertThat(savedSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.TOKEN_REUSE);
    }

    @Test
    void logout_shouldDoNothing_whenTokenIsNull() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.logout(null);

        flushAndClear();

        assertThat(findSession(session).getRevokedAt()).isNull();
    }

    @Test
    void logout_shouldDoNothing_whenTokenIsBlank() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.logout(BLANK_TOKEN);

        flushAndClear();

        assertThat(findSession(session).getRevokedAt()).isNull();
    }

    @Test
    void logout_shouldThrowInvalidTokenAndKeepSessions_whenTokenIsUnknown() {
        var session = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        saveRefreshToken(session, FIRST_LOGIN, LocalDateTime.now().plusDays(1));
        flushAndClear();

        assertThatThrownBy(() -> authService.logout(MALFORMED_TOKEN))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertThat(findSession(session).getRevokedAt()).isNull();
    }

    @Test
    void logout_shouldMakeRefreshImpossible_whenSessionIsRevoked() {
        var loginResult = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), null);
        flushAndClear();
        var refreshedRawToken = authService.refresh(loginResult.getRefreshToken()).getRefreshToken();
        flushAndClear();
        authService.logout(refreshedRawToken);
        flushAndClear();

        assertThatThrownBy(() -> authService.refresh(refreshedRawToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        flushAndClear();

        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(FIRST_USER_ID)).isEmpty();
    }

    @Test
    void logoutAll_shouldRevokeAllActiveSessionsWithLogoutAllReason_whenUserHasSeveralSessions() {
        var firstSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var secondSession = saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(2));
        flushAndClear();

        authService.logoutAll(FIRST_USER_ID);

        flushAndClear();

        assertThat(List.of(findSession(firstSession), findSession(secondSession)))
                .allSatisfy(session -> {
                    assertThat(session.getRevokedAt()).isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
                    assertThat(session.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT_ALL);
                });
    }

    @Test
    void logoutAll_shouldKeepOriginalRevocation_whenSessionIsAlreadyRevoked() {
        var revokedAt = LocalDateTime.now().minusHours(1).truncatedTo(ChronoUnit.MICROS);
        var revokedSession = saveRevokedSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1), revokedAt,
                RefreshSessionRevokeReason.LOGOUT);
        flushAndClear();

        authService.logoutAll(FIRST_USER_ID);

        flushAndClear();

        var savedSession = findSession(revokedSession);

        assertThat(savedSession.getRevokedAt()).isEqualTo(revokedAt);
        assertThat(savedSession.getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT);
    }

    @Test
    void logoutAll_shouldNotRevokeExpiredSessions() {
        var expiredSession = saveSession(FIRST_USER_ID, LocalDateTime.now().minusHours(1));
        flushAndClear();

        authService.logoutAll(FIRST_USER_ID);

        flushAndClear();

        var savedSession = findSession(expiredSession);

        assertThat(savedSession.getRevokedAt()).isNull();
        assertThat(savedSession.getRevokeReason()).isNull();
    }

    @Test
    void logoutAll_shouldNotRevokeOtherUsersSessions() {
        saveSession(FIRST_USER_ID, LocalDateTime.now().plusDays(1));
        var anotherUserSession = saveSession(SECOND_USER_ID, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.logoutAll(FIRST_USER_ID);

        flushAndClear();

        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(FIRST_USER_ID)).isEmpty();
        assertThat(findSession(anotherUserSession).getRevokedAt()).isNull();
    }

    @Test
    void logoutAll_shouldDoNothing_whenUserHasNoSessions() {
        var anotherUserSession = saveSession(SECOND_USER_ID, LocalDateTime.now().plusDays(1));
        flushAndClear();

        authService.logoutAll(FIRST_USER_ID);

        flushAndClear();

        assertThat(refreshSessionRepository.findAll()).hasSize(1);
        assertThat(findSession(anotherUserSession).getRevokedAt()).isNull();
    }

    @Test
    void logoutAll_shouldMakeRefreshImpossible_whenSessionsAreRevoked() {
        var loginResult = authService.login(createLoginRequest(FIRST_LOGIN, PASSWORD), null);
        flushAndClear();
        authService.logoutAll(FIRST_USER_ID);
        flushAndClear();
        var refreshToken = loginResult.getRefreshToken();

        assertThatThrownBy(() -> authService.refresh(refreshToken))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);

        verify(rootClient, times(2)).getUserById(FIRST_USER_ID);
    }

    private JwtRequestDto createLoginRequest(String login, String password) {
        return JwtRequestDto.builder()
                .login(login)
                .password(password)
                .build();
    }

    private RefreshSession saveSession(Long userId, LocalDateTime expiresAt) {
        return refreshSessionRepository.save(createTestRefreshSession(userId, expiresAt));
    }

    private RefreshSession saveRevokedSession(Long userId, LocalDateTime expiresAt, LocalDateTime revokedAt,
                                              RefreshSessionRevokeReason revokeReason) {
        return refreshSessionRepository.save(createRevokedTestRefreshSession(userId, expiresAt, revokedAt,
                revokeReason));
    }

    private StoredRefreshToken saveRefreshToken(RefreshSession session, String login, LocalDateTime expiresAt) {
        return saveRefreshToken(session, login, session.getUserId(), expiresAt);
    }

    private StoredRefreshToken saveRefreshToken(RefreshSession session, String login, Long tokenUserId,
                                                LocalDateTime expiresAt) {
        var rawToken = jwtProvider.generateRefreshToken(login, tokenUserId);
        var refreshToken = refreshTokenRepository.save(createTestRefreshToken(session, hashService.hash(rawToken),
                expiresAt));
        return new StoredRefreshToken(refreshToken, rawToken);
    }

    private RefreshSession findSession(RefreshSession session) {
        return refreshSessionRepository.findById(session.getId()).orElseThrow();
    }

    private RefreshToken findToken(RefreshToken refreshToken) {
        return refreshTokenRepository.findById(refreshToken.getId()).orElseThrow();
    }

    private RefreshToken findTokenByRawToken(String rawToken) {
        return refreshTokenRepository.findByTokenHash(hashService.hash(rawToken)).orElseThrow();
    }

    private void assertTokenNotRotated(RefreshToken refreshToken) {
        var savedToken = findToken(refreshToken);

        assertThat(savedToken.getUsedAt()).isNull();
        assertThat(savedToken.getReplacedBy()).isNull();
    }

    private void assertNoSessionsCreatedAndRootNotCalled() {
        flushAndClear();

        assertThat(refreshSessionRepository.findAll()).isEmpty();
        assertThat(refreshTokenRepository.findAll()).isEmpty();
        verifyNoInteractions(rootClient);
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private record StoredRefreshToken(RefreshToken entity, String rawToken) {
    }
}
