package ust.servicetool.service.security.controller;

import ust.servicetool.common.security.constant.JwtTokensConstants;
import ust.servicetool.common.security.endpoint.annotation.UnsecuredEndpoint;
import ust.servicetool.common.services.utils.CookieUtils;
import ust.servicetool.service.security.domain.JwtRequestDto;
import ust.servicetool.service.security.domain.JwtResponseDto;
import ust.servicetool.service.security.domain.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@UnsecuredEndpoint
public class AuthController {

    @Value("${jwt.cookie.age.refresh}")
    private int refreshTokenExpirationSeconds;

    private final AuthService authService;

    @PostMapping("/login")
    public JwtResponseDto login(@RequestBody @Valid JwtRequestDto authRequest, HttpServletResponse httpResponse) {
        var authResponse = authService.login(authRequest);
        var refreshToken = authResponse.getRefreshToken();
        var refreshTokenCookie = CookieUtils.createHttpOnlyCookie(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME,
                refreshToken, refreshTokenExpirationSeconds);
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
        return authResponse;
    }

    @GetMapping("/refresh")
    public JwtResponseDto refresh(@CookieValue(name = JwtTokensConstants.JWT_REFRESH_TOKEN_NAME, required = false) String refreshToken,
                                  HttpServletResponse httpResponse) {
        var authResponse = authService.refresh(refreshToken);
        var newRefreshToken = authResponse.getRefreshToken();
        var newRefreshTokenCookie = CookieUtils.createHttpOnlyCookie(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME,
                newRefreshToken, refreshTokenExpirationSeconds);
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, newRefreshTokenCookie.toString());
        return authResponse;
    }

    @PostMapping("/logout")
    public void logout(HttpServletResponse httpResponse) {
        var deletionCookie = CookieUtils.createDeletionCookie(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME);
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, deletionCookie.toString());
    }
}
