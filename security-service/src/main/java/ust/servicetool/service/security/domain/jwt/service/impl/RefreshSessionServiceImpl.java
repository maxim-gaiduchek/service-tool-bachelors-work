package ust.servicetool.service.security.domain.jwt.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.mapper.RefreshSessionMapper;
import ust.servicetool.service.security.domain.jwt.repository.RefreshSessionRepository;
import ust.servicetool.service.security.domain.jwt.service.RefreshSessionService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RefreshSessionServiceImpl implements RefreshSessionService {

    private final RefreshSessionRepository refreshSessionRepository;
    private final RefreshSessionMapper refreshSessionMapper;

    @Override
    @Transactional
    public RefreshSession create(Long userId, LocalDateTime expiresAt) {
        var session = refreshSessionMapper.buildEntity(userId, expiresAt);
        return refreshSessionRepository.save(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RefreshSession> findActiveByUserId(Long userId) {
        return refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(userId);
    }

    @Override
    @Transactional
    public void revoke(RefreshSession session, RefreshSessionRevokeReason reason) {
        if (session.getRevokedAt() != null) {
            return;
        }
        session.setRevokedAt(LocalDateTime.now());
        session.setRevokeReason(reason);
        refreshSessionRepository.save(session);
    }

    @Override
    @Transactional
    public void revokeAllByUserId(Long userId, RefreshSessionRevokeReason reason) {
        refreshSessionRepository.revokeAllActiveByUserId(userId, reason, LocalDateTime.now());
    }
}
