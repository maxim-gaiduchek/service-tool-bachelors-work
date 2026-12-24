package ust.servicetool.common.security.service;

import ust.servicetool.common.security.domain.Role;
import io.jsonwebtoken.Claims;

import java.time.Instant;
import java.util.Set;

public interface JwtProvider {

    String generateAccessToken(String login, Long userId, Set<Role> roles);

    String generateRefreshToken(String login, Long userId);

    String generateRefreshToken(String login, Long userId, Instant createdAt);

    void validateAccessToken(String accessToken);

    void validateRefreshToken(String refreshToken);

    Claims getAccessClaims(String accessToken);

    Claims getRefreshClaims(String refreshToken);
}
