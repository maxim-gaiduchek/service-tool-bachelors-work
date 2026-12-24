package ust.servicetool.service.security.domain.jwt.datafactory;

import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;

import java.time.LocalDateTime;

public final class RefreshSessionTestData {

    private RefreshSessionTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static RefreshSession createTestRefreshSession(Long userId, LocalDateTime expiresAt) {
        return RefreshSession.builder()
                .userId(userId)
                .expiresAt(expiresAt)
                .build();
    }

    public static RefreshSession createRevokedTestRefreshSession(Long userId, LocalDateTime expiresAt,
                                                                 LocalDateTime revokedAt,
                                                                 RefreshSessionRevokeReason revokeReason) {
        return RefreshSession.builder()
                .userId(userId)
                .expiresAt(expiresAt)
                .revokedAt(revokedAt)
                .revokeReason(revokeReason)
                .build();
    }
}
