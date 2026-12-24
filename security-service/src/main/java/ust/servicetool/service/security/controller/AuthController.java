package ust.servicetool.service.security.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.common.security.constant.JwtTokensConstants;
import ust.servicetool.common.security.endpoint.annotation.UnsecuredEndpoint;
import ust.servicetool.common.services.utils.CookieUtilsService;
import ust.servicetool.service.security.domain.jwt.dto.JwtRequestDto;
import ust.servicetool.service.security.domain.jwt.dto.JwtResponseDto;
import ust.servicetool.service.security.domain.jwt.mapper.JwtResponseMapper;
import ust.servicetool.service.security.domain.service.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@UnsecuredEndpoint
public class AuthController {

    @Value("${jwt.cookie.age.refresh}")
    private int refreshTokenExpirationSeconds;
    @Value("${jwt.cookie.refresh-path}")
    private String refreshTokenCookiePath;

    private final AuthService authService;
    private final CookieUtilsService cookieUtilsService;
    private final JwtResponseMapper jwtResponseMapper;

    @PostMapping("/login")
    public JwtResponseDto login(@RequestBody @Valid JwtRequestDto authRequest,
                                @CookieValue(name = JwtTokensConstants.JWT_REFRESH_TOKEN_NAME, required = false) String refreshToken,
                                HttpServletResponse httpResponse) {
        var authInfo = authService.login(authRequest, refreshToken);
        var newRefreshToken = authInfo.getRefreshToken();
        var newRefreshTokenCookie = cookieUtilsService.createHttpOnlyCookie(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME,
                newRefreshToken, refreshTokenExpirationSeconds, refreshTokenCookiePath);
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, newRefreshTokenCookie.toString());
        return jwtResponseMapper.toResponseDto(authInfo);
    }

    @PostMapping("/refresh")
    public JwtResponseDto refresh(@CookieValue(name = JwtTokensConstants.JWT_REFRESH_TOKEN_NAME, required = false) String refreshToken,
                                  HttpServletResponse httpResponse) {
        var authInfo = authService.refresh(refreshToken);
        var newRefreshToken = authInfo.getRefreshToken();
        var newRefreshTokenCookie = cookieUtilsService.createHttpOnlyCookie(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME,
                newRefreshToken, refreshTokenExpirationSeconds, refreshTokenCookiePath);
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, newRefreshTokenCookie.toString());
        return jwtResponseMapper.toResponseDto(authInfo);
    }

    @PostMapping("/logout")
    public void logout(@CookieValue(name = JwtTokensConstants.JWT_REFRESH_TOKEN_NAME, required = false) String refreshToken,
                       HttpServletResponse httpResponse) {
        authService.logout(refreshToken);
        var deletionCookie = cookieUtilsService.createDeletionCookie(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME,
                refreshTokenCookiePath);
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, deletionCookie.toString());
    }

    @GetMapping("/csrf")
    public void csrf(CsrfToken csrfToken) {
        csrfToken.getToken();
    }
}
