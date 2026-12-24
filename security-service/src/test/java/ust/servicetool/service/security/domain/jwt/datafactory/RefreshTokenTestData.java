package ust.servicetool.service.security.domain.jwt.datafactory;

import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshToken;

import java.time.LocalDateTime;

public final class RefreshTokenTestData {

    private RefreshTokenTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static RefreshToken createTestRefreshToken(RefreshSession session, String tokenHash,
                                                      LocalDateTime expiresAt) {
        return RefreshToken.builder()
                .session(session)
                .tokenHash(tokenHash)
                .expiresAt(expiresAt)
                .build();
    }
}
