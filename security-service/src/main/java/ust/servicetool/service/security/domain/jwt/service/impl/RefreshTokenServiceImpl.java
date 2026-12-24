package ust.servicetool.service.security.domain.jwt.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.RefreshToken;
import ust.servicetool.service.security.domain.jwt.RefreshTokenRotationResult;
import ust.servicetool.service.security.domain.jwt.mapper.RefreshTokenMapper;
import ust.servicetool.service.security.domain.jwt.repository.RefreshSessionRepository;
import ust.servicetool.service.security.domain.jwt.repository.RefreshTokenRepository;
import ust.servicetool.service.security.domain.jwt.service.RefreshTokenService;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenMapper refreshTokenMapper;
    private final RefreshSessionRepository refreshSessionRepository;

    @Override
    @Transactional
    public RefreshToken create(RefreshSession session, String tokenHash, LocalDateTime expiresAt) {
        var refreshToken = refreshTokenMapper.buildEntity(session, tokenHash, expiresAt);
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    @Transactional(readOnly = true)
    public RefreshToken findByTokenHash(String tokenHash) {
        return refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new AccessException(AccessExceptionCode.INVALID_TOKEN));
    }

    @Override
    @Transactional
    public RefreshToken save(RefreshToken refreshToken) {
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    @Transactional
    public RefreshTokenRotationResult rotate(Long userId, String refreshTokenHash, String newRefreshTokenHash,
                                             LocalDateTime newRefreshTokenExpiresAt) {
        var sessionId = refreshTokenRepository.findSessionIdByTokenHash(refreshTokenHash);
        if (sessionId.isEmpty()) {
            return new RefreshTokenRotationResult(null, RefreshTokenRotationResult.Status.INVALID);
        }
        var session = refreshSessionRepository.findByIdForUpdate(sessionId.get())
                .orElseThrow();
        if (!isSessionOwnedBy(session, userId)) {
            return new RefreshTokenRotationResult(null, RefreshTokenRotationResult.Status.INVALID);
        }
        var now = LocalDateTime.now();
        if (isSessionInactive(session, now)) {
            return new RefreshTokenRotationResult(null, RefreshTokenRotationResult.Status.INVALID);
        }
        var refreshToken = refreshTokenRepository.findByTokenHashForUpdate(refreshTokenHash)
                .orElse(null);
        if (refreshToken == null) {
            return new RefreshTokenRotationResult(null, RefreshTokenRotationResult.Status.INVALID);
        }
        if (refreshToken.getUsedAt() != null) {
            session.setRevokedAt(now);
            session.setRevokeReason(RefreshSessionRevokeReason.TOKEN_REUSE);
            refreshSessionRepository.save(session);
            return new RefreshTokenRotationResult(null, RefreshTokenRotationResult.Status.TOKEN_REUSED);
        }
        if (areRefreshTokensInactive(refreshToken, newRefreshTokenExpiresAt, now)) {
            return new RefreshTokenRotationResult(null, RefreshTokenRotationResult.Status.INVALID);
        }
        return rotateRefreshToken(session, refreshToken, newRefreshTokenHash, newRefreshTokenExpiresAt, now);
    }

    private boolean isSessionOwnedBy(RefreshSession session, Long userId) {
        return Objects.equals(session.getUserId(), userId);
    }

    private boolean isSessionInactive(RefreshSession session, LocalDateTime now) {
        return session.getRevokedAt() != null || !session.getExpiresAt().isAfter(now);
    }

    private boolean areRefreshTokensInactive(RefreshToken refreshToken, LocalDateTime newRefreshTokenExpiresAt,
                                             LocalDateTime now) {
        return refreshToken.getRevokedAt() != null || !refreshToken.getExpiresAt().isAfter(now)
               || !newRefreshTokenExpiresAt.isAfter(now);
    }

    private RefreshTokenRotationResult rotateRefreshToken(RefreshSession session, RefreshToken oldRefreshToken,
                                                          String newRefreshTokenHash, LocalDateTime newRefreshTokenExpiresAt,
                                                          LocalDateTime now) {
        var refreshTokenExpiresAt = newRefreshTokenExpiresAt.isBefore(session.getExpiresAt())
                ? newRefreshTokenExpiresAt
                : session.getExpiresAt();
        var newRefreshToken = refreshTokenMapper.buildEntity(session, newRefreshTokenHash, refreshTokenExpiresAt);
        var savedNewRefreshToken = refreshTokenRepository.save(newRefreshToken);
        oldRefreshToken.setUsedAt(now);
        oldRefreshToken.setReplacedBy(savedNewRefreshToken);
        refreshTokenRepository.save(oldRefreshToken);
        return new RefreshTokenRotationResult(savedNewRefreshToken, RefreshTokenRotationResult.Status.ROTATED);
    }
}
