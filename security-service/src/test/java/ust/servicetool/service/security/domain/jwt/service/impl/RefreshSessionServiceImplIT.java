package ust.servicetool.service.security.domain.jwt.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.repository.RefreshSessionRepository;
import ust.servicetool.service.security.domain.jwt.repository.RefreshTokenRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static ust.servicetool.service.security.domain.jwt.datafactory.RefreshSessionTestData.createRevokedTestRefreshSession;
import static ust.servicetool.service.security.domain.jwt.datafactory.RefreshSessionTestData.createTestRefreshSession;

class RefreshSessionServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private RefreshSessionServiceImpl refreshSessionService;
    @Autowired
    private RefreshSessionRepository refreshSessionRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private Long firstUserId;
    private Long secondUserId;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        refreshSessionRepository.deleteAll();

        firstUserId = GenerationUtils.generateRandomPositiveLongNotIn(1L, 2L, 3L);
        secondUserId = GenerationUtils.generateRandomPositiveLongNotIn(firstUserId, 1L, 2L, 3L);

        refreshSessionRepository.save(createTestRefreshSession(
                firstUserId,
                LocalDateTime.now().plusDays(1)
        ));

        refreshSessionRepository.save(createTestRefreshSession(
                firstUserId,
                LocalDateTime.now().plusDays(2)
        ));

        refreshSessionRepository.save(createRevokedTestRefreshSession(
                firstUserId,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().minusHours(1),
                RefreshSessionRevokeReason.LOGOUT
        ));

        refreshSessionRepository.save(createTestRefreshSession(
                secondUserId,
                LocalDateTime.now().plusDays(1)
        ));

        entityManager.flush();
        entityManager.clear();
    }

    @AfterEach
    void tearDown() {
        refreshTokenRepository.deleteAll();
        refreshSessionRepository.deleteAll();

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void create_shouldSaveSession_whenValidDataProvided() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(firstUserId, secondUserId);
        var expiresAt = LocalDateTime.now().plusDays(1);

        var result = refreshSessionService.create(userId, expiresAt);

        entityManager.flush();
        entityManager.clear();

        var savedSession = refreshSessionRepository.findById(result.getId());

        assertThat(savedSession).isPresent();
        assertThat(savedSession.get().getUserId()).isEqualTo(userId);
        assertThat(savedSession.get().getExpiresAt())
                .isCloseTo(expiresAt, within(1, ChronoUnit.MICROS));
        assertThat(savedSession.get().getRevokedAt()).isNull();
        assertThat(savedSession.get().getRevokeReason()).isNull();
    }

    @Test
    void findActiveByUserId_shouldReturnOnlyActiveSessions_whenUserHasActiveAndRevokedSessions() {
        var sessions = refreshSessionService.findActiveByUserId(firstUserId);

        assertThat(sessions)
                .hasSize(2)
                .allSatisfy(session -> {
                    assertThat(session.getUserId()).isEqualTo(firstUserId);
                    assertThat(session.getRevokedAt()).isNull();
                    assertThat(session.getRevokeReason()).isNull();
                });
    }

    @Test
    void findActiveByUserId_shouldReturnEmptyList_whenUserHasNoSessions() {
        var userId = GenerationUtils.generateRandomPositiveLongNotIn(firstUserId, secondUserId);

        assertThat(refreshSessionService.findActiveByUserId(userId)).isEmpty();
    }

    @Test
    void revoke_shouldSetRevocationData_whenSessionIsActive() {
        var session = refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(firstUserId).getFirst();

        refreshSessionService.revoke(session, RefreshSessionRevokeReason.LOGOUT);

        entityManager.flush();
        entityManager.clear();

        var savedSession = refreshSessionRepository.findById(session.getId());

        assertThat(savedSession).isPresent();
        assertThat(savedSession.get().getRevokedAt()).isNotNull();
        assertThat(savedSession.get().getRevokeReason()).isEqualTo(RefreshSessionRevokeReason.LOGOUT);
    }

    @Test
    void revoke_shouldNotChangeSession_whenSessionIsAlreadyRevoked() {
        var session = refreshSessionRepository.findAll().stream()
                .filter(item -> item.getRevokedAt() != null)
                .findFirst()
                .orElseThrow();

        var revokedAt = session.getRevokedAt();
        var revokeReason = session.getRevokeReason();

        refreshSessionService.revoke(session, RefreshSessionRevokeReason.ADMIN_ACTION);

        entityManager.flush();
        entityManager.clear();

        var savedSession = refreshSessionRepository.findById(session.getId());

        assertThat(savedSession).isPresent();
        assertThat(savedSession.get().getRevokedAt()).isEqualTo(revokedAt);
        assertThat(savedSession.get().getRevokeReason()).isEqualTo(revokeReason);
    }

    @Test
    void revokeAllByUserId_shouldRevokeAllActiveUnexpiredSessions_whenUserHasMultipleSessions() {
        refreshSessionService.revokeAllByUserId(firstUserId, RefreshSessionRevokeReason.LOGOUT_ALL);

        entityManager.flush();
        entityManager.clear();

        var sessions = refreshSessionRepository.findAll()
                .stream()
                .filter(session -> session.getUserId().equals(firstUserId))
                .toList();

        assertThat(sessions).hasSize(3);
        assertThat(sessions)
                .filteredOn(session -> session.getRevokedAt() == null)
                .isEmpty();

        assertThat(sessions)
                .filteredOn(session -> RefreshSessionRevokeReason.LOGOUT_ALL.equals(session.getRevokeReason()))
                .hasSize(2);
    }

    @Test
    void revokeAllByUserId_shouldNotRevokeExpiredSessions_whenUserHasExpiredSessions() {
        var expiredSession = refreshSessionRepository.save(RefreshSession.builder()
                .userId(firstUserId)
                .expiresAt(LocalDateTime.now().minusDays(1))
                .build());

        entityManager.flush();

        refreshSessionService.revokeAllByUserId(firstUserId, RefreshSessionRevokeReason.LOGOUT_ALL);

        entityManager.flush();
        entityManager.clear();

        var savedSession = refreshSessionRepository.findById(expiredSession.getId());

        assertThat(savedSession).isPresent();
        assertThat(savedSession.get().getRevokedAt()).isNull();
        assertThat(savedSession.get().getRevokeReason()).isNull();
    }
}
