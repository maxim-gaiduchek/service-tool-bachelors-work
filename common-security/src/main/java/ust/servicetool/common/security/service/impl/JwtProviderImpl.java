package ust.servicetool.common.security.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ust.servicetool.common.security.constant.JwtClaimsConstants;
import ust.servicetool.common.security.constant.JwtTokensConstants;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.JwtProvider;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Service
public class JwtProviderImpl implements JwtProvider {

    @Value("${jwt.cookie.age.access}")
    private long accessTokenExpirationSeconds;
    @Value("${jwt.cookie.age.refresh}")
    private long refreshTokenExpirationSeconds;

    private final SecretKey jwtAccessSecret;
    private final SecretKey jwtRefreshSecret;

    public JwtProviderImpl(
            @Value("${jwt.secret.access}") String jwtAccessSecret,
            @Value("${jwt.secret.refresh}") String jwtRefreshSecret
    ) {
        this.jwtAccessSecret = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtAccessSecret));
        this.jwtRefreshSecret = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtRefreshSecret));
    }

    @Override
    public String generateAccessToken(String login, Long userId, Set<Role> roles) {
        var now = Instant.now();
        var accessExpirationInstant = now.plusSeconds(accessTokenExpirationSeconds).
                atZone(ZoneId.systemDefault()).toInstant();
        var accessExpiration = Date.from(accessExpirationInstant);
        return Jwts.builder()
                .subject(login)
                .expiration(accessExpiration)
                .signWith(jwtAccessSecret)
                .claim(JwtClaimsConstants.USER_ID_KEY, userId)
                .claim(JwtClaimsConstants.USER_LOGIN_KEY, login)
                .claim(JwtClaimsConstants.USER_ROLES_KEY, roles)
                .claim(JwtClaimsConstants.CLAIMS_CREATED_AT, now.toString())
                .claim(JwtClaimsConstants.TOKEN_TYPE, JwtTokensConstants.JWT_ACCESS_TOKEN_TYPE)
                .compact();
    }

    @Override
    public String generateRefreshToken(String login, Long userId) {
        var now = Instant.now();
        return generateRefreshToken(login, userId, now);
    }

    @Override
    public String generateRefreshToken(String login, Long userId, Instant createdAt) {
        var refreshExpirationInstant = createdAt.plusSeconds(refreshTokenExpirationSeconds)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        var refreshExpiration = Date.from(refreshExpirationInstant);
        return Jwts.builder()
                .subject(login)
                .expiration(refreshExpiration)
                .signWith(jwtRefreshSecret)
                .claim(JwtClaimsConstants.USER_ID_KEY, userId)
                .claim(JwtClaimsConstants.CLAIMS_CREATED_AT, createdAt.toString())
                .claim(JwtClaimsConstants.TOKEN_TYPE, JwtTokensConstants.JWT_REFRESH_TOKEN_TYPE)
                .compact();
    }

    @Override
    public void validateAccessToken(String accessToken) {
        getClaims(accessToken, JwtTokensConstants.JWT_ACCESS_TOKEN_TYPE, jwtAccessSecret);
    }

    @Override
    public void validateRefreshToken(String refreshToken) {
        getClaims(refreshToken, JwtTokensConstants.JWT_REFRESH_TOKEN_TYPE, jwtRefreshSecret);
    }

    @Override
    public Claims getAccessClaims(String accessToken) {
        return getClaims(accessToken, JwtTokensConstants.JWT_ACCESS_TOKEN_TYPE, jwtAccessSecret);
    }

    @Override
    public Claims getRefreshClaims(String refreshToken) {
        return getClaims(refreshToken, JwtTokensConstants.JWT_REFRESH_TOKEN_TYPE, jwtRefreshSecret);
    }

    private Claims getClaims(String token, String type, SecretKey secret) {
        return validateTokenAndGetClaims(token, type, secret);
    }

    private Claims validateTokenAndGetClaims(String token, String type, SecretKey secret) throws AuthorizationException {
        if (StringUtils.isBlank(token)) {
            throw new AuthorizationException(AccessExceptionCode.TOKEN_REQUIRED);
        }
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(secret)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException expEx) {
            throw new AuthorizationException(AccessExceptionCode.EXPIRED_TOKEN);
        } catch (Exception mjEx) {
            throw new AuthorizationException(AccessExceptionCode.INVALID_TOKEN);
        }
        if (!Objects.equals(claims.get(JwtClaimsConstants.TOKEN_TYPE), type)) {
            throw new AuthorizationException(AccessExceptionCode.INVALID_TOKEN);
        }
        return claims;
    }
}
