package ust.servicetool.service.security.domain.jwt.service;

import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;

import java.time.LocalDateTime;
import java.util.List;

public interface RefreshSessionService {

    RefreshSession create(Long userId, LocalDateTime expiresAt);

    List<RefreshSession> findActiveByUserId(Long userId);

    void revoke(RefreshSession session, RefreshSessionRevokeReason reason);

    void revokeAllByUserId(Long userId, RefreshSessionRevokeReason reason);
}
