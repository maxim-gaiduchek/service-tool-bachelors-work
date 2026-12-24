package ust.servicetool.service.security.domain.jwt.service;

import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshToken;
import ust.servicetool.service.security.domain.jwt.RefreshTokenRotationResult;

import java.time.LocalDateTime;

public interface RefreshTokenService {

    RefreshToken create(RefreshSession session, String refreshToken, LocalDateTime refreshTokenExpiresAt);

    RefreshToken findByTokenHash(String refreshToken);

    RefreshToken save(RefreshToken refreshToken);

    RefreshTokenRotationResult rotate(Long userId, String refreshTokenHash, String newRefreshTokenHash,
                                      LocalDateTime newRefreshTokenExpiresAt);
}
