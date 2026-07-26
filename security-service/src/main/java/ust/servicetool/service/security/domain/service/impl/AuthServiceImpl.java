package ust.servicetool.service.security.domain.service.impl;

import ust.servicetool.common.security.constant.JwtClaimsConstants;
import ust.servicetool.common.security.service.JwtProvider;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.service.security.domain.JwtRequestDto;
import ust.servicetool.service.security.domain.JwtResponseDto;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;
import ust.servicetool.service.security.domain.mapper.JwtResponseMapper;
import ust.servicetool.service.security.domain.service.AuthService;
import ust.servicetool.service.security.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtProvider jwtProvider;
    private final JwtResponseMapper jwtResponseMapper;
    private final UserService userService;
    private final UserAuthService userAuthService;

    @Override
    public JwtResponseDto login(JwtRequestDto authRequest) {
        var login = authRequest.getLogin();
        var password = authRequest.getPassword();
        var userAuth = userAuthService.findByLogin(login)
                .orElseThrow(() -> new AccessException(AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD));
        checkPasswords(password, userAuth.getPassword());
        return buildResponse(userAuth);
    }

    private void checkPasswords(String password, String userPassword) {
        if (!userPassword.equals(password)) {
            throw new AccessException(AccessExceptionCode.INVALID_LOGIN_OR_PASSWORD);
        }
    }

    @Override
    public JwtResponseDto refresh(String refreshToken) {
        var claims = jwtProvider.getRefreshClaims(refreshToken);
        var userId = claims.get(JwtClaimsConstants.USER_ID_KEY, Long.class);
        var userAuth = userAuthService.findByUserIdAndAuthEnabled(userId)
                .orElseThrow(() -> new AccessException(AccessExceptionCode.INVALID_TOKEN));
        return buildResponse(userAuth);
    }

    private JwtResponseDto buildResponse(UserAuth userAuth) {
        var userId = userAuth.getUserId();
        var login = userAuth.getLogin();
        var user = userService.getById(userId);
        var roles = user.getRoles();
        var accessToken = jwtProvider.generateAccessToken(login, user.getId(), roles);
        var refreshToken = jwtProvider.generateRefreshToken(login, user.getId());
        return jwtResponseMapper.buildDto(accessToken, refreshToken, user.getId());
    }
}
