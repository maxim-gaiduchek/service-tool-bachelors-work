package ust.servicetool.service.security.domain.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.constant.JwtClaimsConstants;
import ust.servicetool.common.security.domain.user.dto.UserDto;
import ust.servicetool.common.security.service.JwtProvider;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;
import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.RefreshTokenRotationResult;
import ust.servicetool.service.security.domain.jwt.dto.JwtInfoDto;
import ust.servicetool.service.security.domain.jwt.dto.JwtRequestDto;
import ust.servicetool.service.security.domain.jwt.mapper.JwtInfoMapper;
import ust.servicetool.service.security.domain.jwt.service.RefreshSessionService;
import ust.servicetool.service.security.domain.jwt.service.RefreshTokenService;
import ust.servicetool.service.security.domain.service.AuthService;
import ust.servicetool.service.security.domain.service.HashService;
import ust.servicetool.service.security.domain.user.service.UserService;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    @Value("${jwt.cookie.age.refresh}")
    private long refreshTokenExpirationSeconds;

    private final JwtProvider jwtProvider;
    private final JwtInfoMapper jwtInfoMapper;
    private final UserService userService;
    private final UserAuthService userAuthService;
    private final RefreshSessionService refreshSessionService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final HashService hashService;

    @Override
    @Transactional
    public JwtInfoDto login(JwtRequestDto authRequest, String oldRefreshToken) {
        var login = authRequest.getLogin();
        var password = authRequest.getPassword();
        var userAuth = userAuthService.findByLoginAndAuthEnabled(login)
                .orElseThrow(() -> new AccessException(AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD));
        checkPasswords(password, userAuth.getPassword());
        revokeRefreshSession(oldRefreshToken, RefreshSessionRevokeReason.RELOGIN);
        var savedUserAuth = userAuthService.upgradeUserPasswordEncoding(userAuth, password);
        var user = userService.getById(savedUserAuth.getUserId());
        var createdAt = LocalDateTime.now();
        var sessionExpiresAt = createdAt.plusSeconds(refreshTokenExpirationSeconds);
        var session = refreshSessionService.create(user.getId(), sessionExpiresAt);
        return generateTokens(savedUserAuth, user, session, createdAt);
    }

    @Override
    public JwtInfoDto refresh(String refreshToken) {
        var claims = jwtProvider.getRefreshClaims(refreshToken);
        var userId = claims.get(JwtClaimsConstants.USER_ID_KEY, Long.class);
        var userAuth = userAuthService.findByUserIdAndAuthEnabled(userId)
                .orElseThrow(() -> new AccessException(AccessExceptionCode.INVALID_TOKEN));
        var user = userService.getById(userId);
        return generateAndRotateTokens(userAuth, user, refreshToken);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        revokeRefreshSession(refreshToken, RefreshSessionRevokeReason.LOGOUT);
    }

    @Override
    @Transactional
    public void logoutAll(Long userId) {
        refreshSessionService.revokeAllByUserId(userId, RefreshSessionRevokeReason.LOGOUT_ALL);
    }

    private void checkPasswords(String password, String userPassword) {
        if (!passwordEncoder.matches(password, userPassword)) {
            throw new AccessException(AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD);
        }
    }

    private JwtInfoDto generateTokens(UserAuth userAuth, UserDto user, RefreshSession session, LocalDateTime createdAt) {
        var login = userAuth.getLogin();
        var userId = user.getId();
        var roles = user.getRoles();
        var createdAtInstant = createdAt.atZone(ZoneId.systemDefault()).toInstant();
        var accessToken = jwtProvider.generateAccessToken(login, userId, roles);
        var refreshToken = jwtProvider.generateRefreshToken(login, userId, createdAtInstant);
        var refreshTokenHash = hashService.hash(refreshToken);
        var refreshTokenExpiresAt = getRefreshTokenExpiresAt(session, createdAt);
        refreshTokenService.create(session, refreshTokenHash, refreshTokenExpiresAt);
        return jwtInfoMapper.buildInfoDto(accessToken, refreshToken, userId);
    }

    private JwtInfoDto generateAndRotateTokens(UserAuth userAuth, UserDto user, String refreshToken) {
        var roles = user.getRoles();
        var now = LocalDateTime.now();
        var nowInstant = now.atZone(ZoneId.systemDefault()).toInstant();
        var accessToken = jwtProvider.generateAccessToken(userAuth.getLogin(), user.getId(), roles);
        var newRefreshToken = jwtProvider.generateRefreshToken(userAuth.getLogin(), user.getId(), nowInstant);
        var refreshTokenHash = hashService.hash(refreshToken);
        var newRefreshTokenHash = hashService.hash(newRefreshToken);
        var newRefreshTokenExpiresAt = now.plusSeconds(refreshTokenExpirationSeconds);
        var rotationResult = refreshTokenService.rotate(userAuth.getUserId(), refreshTokenHash, newRefreshTokenHash,
                newRefreshTokenExpiresAt);
        if (!RefreshTokenRotationResult.Status.ROTATED.equals(rotationResult.status())) {
            throw new AccessException(AccessExceptionCode.INVALID_TOKEN);
        }
        return jwtInfoMapper.buildInfoDto(accessToken, newRefreshToken, user.getId());
    }

    private void revokeRefreshSession(String refreshToken, RefreshSessionRevokeReason revokeReason) {
        if (StringUtils.isBlank(refreshToken)) {
            return;
        }
        var refreshTokenHash = hashService.hash(refreshToken);
        var refreshTokenEntity = refreshTokenService.findByTokenHash(refreshTokenHash);
        refreshSessionService.revoke(refreshTokenEntity.getSession(), revokeReason);
    }

    private LocalDateTime getRefreshTokenExpiresAt(RefreshSession session, LocalDateTime createdAt) {
        var refreshTokenExpiresAt = createdAt.plusSeconds(refreshTokenExpirationSeconds);
        if (refreshTokenExpiresAt.isBefore(session.getExpiresAt())) {
            return refreshTokenExpiresAt;
        }
        return session.getExpiresAt();
    }
}
