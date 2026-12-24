package ust.servicetool.service.security.controller;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ust.servicetool.common.security.constant.JwtTokensConstants;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.security.client.RootClient;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.jwt.repository.RefreshSessionRepository;
import ust.servicetool.service.security.domain.jwt.repository.RefreshTokenRepository;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doReturn;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ust.servicetool.service.security.domain.auth.datafactory.UserAuthTestData.createTestUserAuth;
import static ust.servicetool.service.security.domain.user.datafactory.UserTestData.createTestUserDto;

class AuthControllerIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/security";
    private static final String LOGIN_URL = CONTEXT_PATH + "/auth/login";
    private static final String REFRESH_URL = CONTEXT_PATH + "/auth/refresh";
    private static final String LOGOUT_URL = CONTEXT_PATH + "/auth/logout";
    private static final String CSRF_URL = CONTEXT_PATH + "/auth/csrf";
    private static final String REFRESH_COOKIE_PATH = CONTEXT_PATH + "/auth";

    private static final int USER_INDEX = 10;
    private static final Long USER_ID = 11L;
    private static final String LOGIN = "test-login-10";
    private static final String PASSWORD = "SecurePassword123!";
    private static final String INVALID_PASSWORD = "InvalidPassword123!";
    private static final String NOT_EXISTING_LOGIN = "not-existing-login";

    private static final Long DEFAULT_ADMIN_USER_ID = 1L;
    private static final String DEFAULT_ADMIN_LOGIN = "123";
    private static final String DEFAULT_ADMIN_PASSWORD = "123";

    private static final String INVALID_LOGIN_OR_PASSWORD_CODE = "SEC-AUTH-006";
    private static final String INVALID_CSRF_TOKEN_CODE = "SEC-AUTH-007";
    private static final String TOKEN_REQUIRED_CODE = "SEC-AUTH-003";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserAuthRepository userAuthRepository;
    @Autowired
    private RefreshSessionRepository refreshSessionRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private RootClient rootClient;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        refreshSessionRepository.deleteAll();
        userAuthRepository.save(createTestUserAuth(USER_INDEX, true, passwordEncoder.encode(PASSWORD)));

        doReturn(createTestUserDto(USER_ID, Set.of(Role.ROLE_SERVICE_MANAGER))).when(rootClient).getUserById(USER_ID);
        doReturn(createTestUserDto(DEFAULT_ADMIN_USER_ID, Set.of(Role.ROLE_ADMIN)))
                .when(rootClient).getUserById(DEFAULT_ADMIN_USER_ID);
    }

    @Test
    void csrf_shouldIssueReadableXsrfCookie() throws Exception {
        mockMvc.perform(withContextPath(get(CSRF_URL)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("XSRF-TOKEN"))
                .andExpect(cookie().httpOnly("XSRF-TOKEN", false))
                .andExpect(cookie().path("XSRF-TOKEN", "/"));
    }

    @Test
    void login_shouldReturnForbidden_whenCsrfTokenIsMissing() throws Exception {
        mockMvc.perform(withContextPath(post(LOGIN_URL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(LOGIN, PASSWORD)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(INVALID_CSRF_TOKEN_CODE))
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));

        assertThat(refreshSessionRepository.findAll()).isEmpty();
    }

    @Test
    void login_shouldSetHardenedRefreshCookieAndNotReturnRefreshTokenInBody_whenCredentialsAreValid() throws Exception {
        mockMvc.perform(withContextPath(post(LOGIN_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(LOGIN, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.userId").value(USER_ID))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        containsString(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME + "=")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Secure")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("SameSite=Lax")))
                .andExpect(cookie().path(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME, REFRESH_COOKIE_PATH));
    }

    @Test
    void login_shouldReturnSameErrorForUnknownLoginAndInvalidPassword() throws Exception {
        mockMvc.perform(withContextPath(post(LOGIN_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(NOT_EXISTING_LOGIN, PASSWORD)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(INVALID_LOGIN_OR_PASSWORD_CODE));

        mockMvc.perform(withContextPath(post(LOGIN_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(LOGIN, INVALID_PASSWORD)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(INVALID_LOGIN_OR_PASSWORD_CODE));
    }

    @Test
    void refresh_shouldReturnForbidden_whenCsrfTokenIsMissing() throws Exception {
        var refreshCookie = loginAndGetRefreshCookie();

        mockMvc.perform(withContextPath(post(REFRESH_URL))
                        .cookie(refreshCookie))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(INVALID_CSRF_TOKEN_CODE))
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
    }

    @Test
    void refresh_shouldRotateRefreshCookie_whenCookieIsValid() throws Exception {
        var refreshCookie = loginAndGetRefreshCookie();

        var newRefreshCookie = mockMvc.perform(withContextPath(post(REFRESH_URL))
                        .with(csrf())
                        .cookie(refreshCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andReturn()
                .getResponse()
                .getCookie(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME);

        assertThat(newRefreshCookie).isNotNull();
        assertThat(newRefreshCookie.getValue()).isNotEqualTo(refreshCookie.getValue());
    }

    @Test
    void refresh_shouldReturnUnauthorized_whenCookieIsMissing() throws Exception {
        mockMvc.perform(withContextPath(post(REFRESH_URL))
                        .with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(TOKEN_REQUIRED_CODE));
    }

    @Test
    void logout_shouldExpireRefreshCookieAndRevokeSession() throws Exception {
        var refreshCookie = loginAndGetRefreshCookie();

        mockMvc.perform(withContextPath(post(LOGOUT_URL))
                        .with(csrf())
                        .cookie(refreshCookie))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME, 0))
                .andExpect(cookie().httpOnly(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME, true))
                .andExpect(cookie().path(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME, REFRESH_COOKIE_PATH));

        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(USER_ID)).isEmpty();
    }

    @Test
    void logout_shouldReturnForbidden_whenCsrfTokenIsMissing() throws Exception {
        var refreshCookie = loginAndGetRefreshCookie();

        mockMvc.perform(withContextPath(post(LOGOUT_URL))
                        .cookie(refreshCookie))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(INVALID_CSRF_TOKEN_CODE));

        assertThat(refreshSessionRepository.findAllByUserIdAndRevokedAtIsNull(USER_ID)).hasSize(1);
    }

    private Cookie loginAndGetRefreshCookie() throws Exception {
        return mockMvc.perform(withContextPath(post(LOGIN_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(LOGIN, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getCookie(JwtTokensConstants.JWT_REFRESH_TOKEN_NAME);
    }

    private MockHttpServletRequestBuilder withContextPath(MockHttpServletRequestBuilder requestBuilder) {
        return requestBuilder.contextPath(CONTEXT_PATH);
    }

    private String loginBody(String login, String password) {
        return """
                {"login": "%s", "password": "%s"}
                """.formatted(login, password);
    }
}
