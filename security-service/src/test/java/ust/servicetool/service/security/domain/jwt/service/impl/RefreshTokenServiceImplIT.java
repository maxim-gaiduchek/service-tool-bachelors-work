package ust.servicetool.service.security.domain.jwt.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.RefreshTokenRotationResult;
import ust.servicetool.service.security.domain.jwt.repository.RefreshSessionRepository;
import ust.servicetool.service.security.domain.jwt.repository.RefreshTokenRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.doReturn;
import static ust.servicetool.service.security.domain.jwt.datafactory.RefreshSessionTestData.createTestRefreshSession;
import static ust.servicetool.service.security.domain.jwt.datafactory.RefreshTokenTestData.createTestRefreshToken;

class RefreshTokenServiceImplIT extends AbstractIntegrationTest {

    private static final Long FIRST_USER_ID = 1L;
    private static final Long SECOND_USER_ID = 2L;

    private static final String FIRST_TOKEN_HASH = "a".repeat(64);
    private static final String SECOND_TOKEN_HASH = "b".repeat(64);
    private static final String THIRD_TOKEN_HASH = "c".repeat(64);

    @Autowired
    private RefreshTokenServiceImpl refreshTokenService;
    @MockitoSpyBean
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private RefreshSessionRepository refreshSessionRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private RefreshSession firstSession;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        refreshSessionRepository.deleteAll();

        firstSession = refreshSessionRepository.save(createTestRefreshSession(
                FIRST_USER_ID,
                LocalDateTime.now().plusDays(7)
        ));

        refreshSessionRepository.save(createTestRefreshSession(
                SECOND_USER_ID,
                LocalDateTime.now().plusDays(7)
        ));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void create_shouldSaveRefreshToken_whenValidDataProvided() {
        var expiresAt = LocalDateTime.now().plusDays(1);

        var result = refreshTokenService.create(firstSession, FIRST_TOKEN_HASH, expiresAt);

        entityManager.flush();
        entityManager.clear();

        var savedToken = refreshTokenRepository.findById(result.getId());

        assertThat(savedToken).isPresent();
        assertThat(savedToken.get().getTokenHash()).isEqualTo(FIRST_TOKEN_HASH);
        assertThat(savedToken.get().getSession().getId()).isEqualTo(firstSession.getId());
        assertThat(savedToken.get().getExpiresAt()).isCloseTo(expiresAt,
                within(1, ChronoUnit.MICROS));
        assertThat(savedToken.get().getUsedAt()).isNull();
        assertThat(savedToken.get().getRevokedAt()).isNull();
        assertThat(savedToken.get().getReplacedBy()).isNull();
    }

    @Test
    void findByTokenHash_shouldReturnRefreshToken_whenTokenExists() {
        var token = refreshTokenRepository.save(createTestRefreshToken(firstSession, FIRST_TOKEN_HASH,
                LocalDateTime.now().plusDays(1)));

        var result = refreshTokenService.findByTokenHash(FIRST_TOKEN_HASH);

        assertThat(result.getId()).isEqualTo(token.getId());
        assertThat(result.getTokenHash()).isEqualTo(FIRST_TOKEN_HASH);
        assertThat(result.getSession().getId()).isEqualTo(firstSession.getId());
    }

    @Test
    void findByTokenHash_shouldThrowAccessException_whenTokenDoesNotExist() {
        var tokenHash = "d".repeat(64);

        assertThatThrownBy(() -> refreshTokenService.findByTokenHash(tokenHash))
                .isInstanceOf(AccessException.class);
    }

    @Test
    void save_shouldUpdateRefreshToken_whenTokenExists() {
        var token = refreshTokenRepository.save(createTestRefreshToken(firstSession, FIRST_TOKEN_HASH,
                LocalDateTime.now().plusDays(1)));
        var revokedAt = LocalDateTime.now();

        token.setRevokedAt(revokedAt);

        var result = refreshTokenService.save(token);

        entityManager.flush();
        entityManager.clear();

        var savedToken = refreshTokenRepository.findById(result.getId());

        assertThat(savedToken).isPresent();
        assertThat(savedToken.get().getRevokedAt()).isCloseTo(revokedAt,
                within(1, ChronoUnit.MICROS));
    }

    @Test
    void rotate_shouldRotateRefreshToken_whenTokenIsActive() {
        var oldToken = refreshTokenRepository.save(createTestRefreshToken(firstSession, FIRST_TOKEN_HASH,
                LocalDateTime.now().plusDays(2)));
        var newTokenExpiresAt = LocalDateTime.now().plusDays(1);

        var result = refreshTokenService.rotate(FIRST_USER_ID, FIRST_TOKEN_HASH, SECOND_TOKEN_HASH, newTokenExpiresAt);

        entityManager.flush();
        entityManager.clear();

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.ROTATED);
        assertThat(result.refreshToken()).isNotNull();

        var savedOldToken = refreshTokenRepository.findById(oldToken.getId());
        var savedNewToken = refreshTokenRepository.findByTokenHash(SECOND_TOKEN_HASH);

        assertThat(savedOldToken).isPresent();
        assertThat(savedOldToken.get().getUsedAt()).isNotNull();
        assertThat(savedOldToken.get().getReplacedBy()).isNotNull();
        assertThat(savedOldToken.get().getReplacedBy().getTokenHash()).isEqualTo(SECOND_TOKEN_HASH);

        assertThat(savedNewToken).isPresent();
        assertThat(savedNewToken.get().getSession().getId()).isEqualTo(firstSession.getId());
        assertThat(savedNewToken.get().getExpiresAt()).isCloseTo(newTokenExpiresAt,
                within(1, ChronoUnit.MICROS));
        assertThat(savedNewToken.get().getUsedAt()).isNull();
        assertThat(savedNewToken.get().getRevokedAt()).isNull();
    }

    @Test
    void rotate_shouldLimitNewTokenExpirationToSessionExpiration_whenTokenExpiresLater() {
        var sessionExpiresAt = LocalDateTime.now().plusDays(2);
        var session = refreshSessionRepository.save(createTestRefreshSession(3L, sessionExpiresAt));
        refreshTokenRepository.save(createTestRefreshToken(session, FIRST_TOKEN_HASH,
                LocalDateTime.now().plusDays(1)));

        var result = refreshTokenService.rotate(session.getUserId(), FIRST_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(5));

        entityManager.flush();
        entityManager.clear();

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.ROTATED);

        var savedNewToken = refreshTokenRepository.findByTokenHash(SECOND_TOKEN_HASH);

        assertThat(savedNewToken).isPresent();
        assertThat(savedNewToken.get().getExpiresAt()).isCloseTo(sessionExpiresAt,
                within(1, ChronoUnit.MICROS));
    }

    @Test
    void rotate_shouldReturnInvalid_whenTokenDoesNotExist() {
        var result = refreshTokenService.rotate(FIRST_USER_ID, THIRD_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(1));

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.INVALID);
        assertThat(result.refreshToken()).isNull();
    }

    @Test
    void rotate_shouldReturnInvalidAndNotRotate_whenUserIdDoesNotMatchSessionOwner() {
        var token = refreshTokenRepository.save(createTestRefreshToken(firstSession, FIRST_TOKEN_HASH,
                LocalDateTime.now().plusDays(1)));

        var result = refreshTokenService.rotate(SECOND_USER_ID, FIRST_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(1));

        entityManager.flush();
        entityManager.clear();

        var savedToken = refreshTokenRepository.findById(token.getId()).orElseThrow();
        var savedSession = refreshSessionRepository.findById(firstSession.getId()).orElseThrow();

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.INVALID);
        assertThat(result.refreshToken()).isNull();
        assertThat(savedToken.getUsedAt()).isNull();
        assertThat(savedToken.getReplacedBy()).isNull();
        assertThat(savedSession.getRevokedAt()).isNull();
        assertThat(refreshTokenRepository.findByTokenHash(SECOND_TOKEN_HASH)).isEmpty();
    }

    @Test
    void rotate_shouldReturnInvalidAndNotRevokeSession_whenUsedTokenIsPresentedByAnotherUser() {
        var oldToken = createTestRefreshToken(firstSession, FIRST_TOKEN_HASH, LocalDateTime.now().plusDays(1));
        oldToken.setUsedAt(LocalDateTime.now().minusMinutes(1));
        refreshTokenRepository.save(oldToken);

        var result = refreshTokenService.rotate(SECOND_USER_ID, FIRST_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(1));

        entityManager.flush();
        entityManager.clear();

        var savedSession = refreshSessionRepository.findById(firstSession.getId()).orElseThrow();

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.INVALID);
        assertThat(savedSession.getRevokedAt()).isNull();
        assertThat(savedSession.getRevokeReason()).isNull();
    }

    @Test
    void rotate_shouldReturnInvalid_whenUserIdIsNull() {
        refreshTokenRepository.save(createTestRefreshToken(firstSession, FIRST_TOKEN_HASH,
                LocalDateTime.now().plusDays(1)));

        var result = refreshTokenService.rotate(null, FIRST_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(1));

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.INVALID);
        assertThat(refreshTokenRepository.findByTokenHash(SECOND_TOKEN_HASH)).isEmpty();
    }

    @Test
    void rotate_shouldReturnInvalid_whenSessionIsRevoked() {
        var session = refreshSessionRepository.findById(firstSession.getId()).orElseThrow();
        session.setRevokedAt(LocalDateTime.now());
        session.setRevokeReason(RefreshSessionRevokeReason.LOGOUT);
        refreshSessionRepository.save(session);

        refreshTokenRepository.save(createTestRefreshToken(session, FIRST_TOKEN_HASH, LocalDateTime.now().plusDays(1)));

        var result = refreshTokenService.rotate(FIRST_USER_ID, FIRST_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(1));

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.INVALID);
        assertThat(result.refreshToken()).isNull();
        assertThat(refreshTokenRepository.findByTokenHash(SECOND_TOKEN_HASH)).isEmpty();
    }

    @Test
    void rotate_shouldReturnInvalid_whenRefreshTokenIsExpired() {
        refreshTokenRepository.save(createTestRefreshToken(firstSession, FIRST_TOKEN_HASH,
                LocalDateTime.now().minusDays(1)));

        var result = refreshTokenService.rotate(FIRST_USER_ID, FIRST_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(1));

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.INVALID);
        assertThat(result.refreshToken()).isNull();
        assertThat(refreshTokenRepository.findByTokenHash(SECOND_TOKEN_HASH)).isEmpty();
    }

    @Test
    void rotate_shouldRevokeSession_whenRefreshTokenWasAlreadyUsed() {
        var oldToken = createTestRefreshToken(firstSession, FIRST_TOKEN_HASH, LocalDateTime.now().plusDays(1));
        oldToken.setUsedAt(LocalDateTime.now().minusMinutes(1));
        refreshTokenRepository.save(oldToken);

        var result = refreshTokenService.rotate(FIRST_USER_ID, FIRST_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(1));

        entityManager.flush();
        entityManager.clear();

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.TOKEN_REUSED);
        assertThat(result.refreshToken()).isNull();

        var savedSession = refreshSessionRepository.findById(firstSession.getId());

        assertThat(savedSession).isPresent();
        assertThat(savedSession.get().getRevokedAt()).isNotNull();
        assertThat(savedSession.get().getRevokeReason())
                .isEqualTo(RefreshSessionRevokeReason.TOKEN_REUSE);

        assertThat(refreshTokenRepository.findByTokenHash(SECOND_TOKEN_HASH)).isEmpty();
    }

    @Test
    void rotate_shouldReturnInvalid_whenRefreshTokenNotFoundAfterSessionLookup() {
        var token = refreshTokenRepository.save(createTestRefreshToken(firstSession, FIRST_TOKEN_HASH,
                LocalDateTime.now().plusDays(1)));

        doReturn(Optional.empty())
                .when(refreshTokenRepository)
                .findByTokenHashForUpdate(FIRST_TOKEN_HASH);

        var result = refreshTokenService.rotate(FIRST_USER_ID, FIRST_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(1));

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.INVALID);
        assertThat(result.refreshToken()).isNull();
        assertThat(refreshTokenRepository.findById(token.getId())).isPresent();
        assertThat(refreshTokenRepository.findByTokenHash(SECOND_TOKEN_HASH)).isEmpty();
    }

    @Test
    void rotate_shouldReturnInvalid_whenRefreshTokenIsRevoked() {
        var token = createTestRefreshToken(firstSession, FIRST_TOKEN_HASH, LocalDateTime.now().plusDays(1));
        token.setRevokedAt(LocalDateTime.now().minusMinutes(1));
        refreshTokenRepository.save(token);

        var result = refreshTokenService.rotate(FIRST_USER_ID, FIRST_TOKEN_HASH, SECOND_TOKEN_HASH,
                LocalDateTime.now().plusDays(1));

        assertThat(result.status()).isEqualTo(RefreshTokenRotationResult.Status.INVALID);
        assertThat(result.refreshToken()).isNull();
        assertThat(refreshTokenRepository.findByTokenHash(SECOND_TOKEN_HASH)).isEmpty();
    }
}
