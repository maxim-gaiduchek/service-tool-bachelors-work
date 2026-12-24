package ust.servicetool.service.security.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ust.servicetool.common.security.constant.CustomSecurityHttpHeaders;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.JwtProvider;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.notification.service.NotificationService;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserAuthTechnicalControllerIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/security";
    private static final String INTERNAL_URL = CONTEXT_PATH + "/users/auth/internal";

    private static final Long USER_ID = 50L;
    private static final String LOGIN = "technical-login";
    private static final String INVALID_API_KEY = "invalid-api-key";
    private static final String API_KEY_REQUIRED_CODE = "SEC-AUTH-005";
    private static final String INVALID_DTO_CODE = "API-VLD-001";
    private static final String EMAIL_ALREADY_EXISTS_CODE = "SEC-USAU-004";
    private static final String EMAIL_CHECK_URL = INTERNAL_URL + "/email-check";
    private static final Long OTHER_USER_ID = 51L;
    private static final String EMAIL = "technical@example.com";

    @Value("${security.api-key}")
    private String apiKey;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private UserAuthRepository userAuthRepository;

    @MockitoBean
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        userAuthRepository.deleteAll();
    }

    @Test
    void create_shouldReturnUnauthorized_whenApiKeyIsMissing() throws Exception {
        mockMvc.perform(withContextPath(post(INTERNAL_URL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCredentialsBody()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(API_KEY_REQUIRED_CODE));

        assertThat(userAuthRepository.findByUserId(USER_ID)).isEmpty();
    }

    @Test
    void create_shouldReturnUnauthorized_whenApiKeyIsInvalid() throws Exception {
        mockMvc.perform(withContextPath(post(INTERNAL_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, INVALID_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCredentialsBody()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(API_KEY_REQUIRED_CODE));

        assertThat(userAuthRepository.findByUserId(USER_ID)).isEmpty();
    }

    @Test
    void create_shouldReturnUnauthorized_whenOnlyUserAccessTokenIsProvided() throws Exception {
        var accessToken = jwtProvider.generateAccessToken(LOGIN, USER_ID, Set.of(Role.ROLE_ADMIN));

        mockMvc.perform(withContextPath(post(INTERNAL_URL))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCredentialsBody()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(API_KEY_REQUIRED_CODE));

        assertThat(userAuthRepository.findByUserId(USER_ID)).isEmpty();
    }

    @Test
    void update_shouldReturnUnauthorized_whenApiKeyIsMissing() throws Exception {
        mockMvc.perform(withContextPath(put(INTERNAL_URL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateCredentialsBody()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(API_KEY_REQUIRED_CODE));
    }

    @Test
    void create_shouldCreateUserAuthWithoutCsrfToken_whenApiKeyIsValid() throws Exception {
        mockMvc.perform(withContextPath(post(INTERNAL_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCredentialsBody()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value(LOGIN));

        assertThat(userAuthRepository.findByUserId(USER_ID)).isPresent();
    }

    @Test
    void update_shouldUpdateUserAuthWithoutCsrfToken_whenApiKeyIsValid() throws Exception {
        mockMvc.perform(withContextPath(post(INTERNAL_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCredentialsBody()))
                .andExpect(status().isOk());

        mockMvc.perform(withContextPath(put(INTERNAL_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateCredentialsBody()))
                .andExpect(status().isOk());

        assertThat(userAuthRepository.findByUserId(USER_ID).orElseThrow().getAuthEnabled()).isFalse();
    }

    @Test
    void create_shouldReturnBadRequest_whenPasswordIsTooShort() throws Exception {
        mockMvc.perform(withContextPath(post(INTERNAL_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationType": "AUTHORITY_REGISTRATION",
                                  "userId": %d,
                                  "login": "%s",
                                  "email": "technical@example.com",
                                  "password": "Short12"
                                }
                                """.formatted(USER_ID, LOGIN)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(INVALID_DTO_CODE));

        assertThat(userAuthRepository.findByUserId(USER_ID)).isEmpty();
    }

    @Test
    void create_shouldReturnBadRequest_whenPasswordContainsControlCharacters() throws Exception {
        mockMvc.perform(withContextPath(post(INTERNAL_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationType": "AUTHORITY_REGISTRATION",
                                  "userId": %d,
                                  "login": "%s",
                                  "email": "technical@example.com",
                                  "password": "Secure\\u0007Password"
                                }
                                """.formatted(USER_ID, LOGIN)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(INVALID_DTO_CODE));

        assertThat(userAuthRepository.findByUserId(USER_ID)).isEmpty();
    }

    @Test
    void checkEmailAvailability_shouldReturnBadRequest_whenEmailBelongsToAnotherUser() throws Exception {
        createUserAuth();

        mockMvc.perform(withContextPath(post(EMAIL_CHECK_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emailCheckBody(OTHER_USER_ID, EMAIL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(EMAIL_ALREADY_EXISTS_CODE));
    }

    @Test
    void checkEmailAvailability_shouldReturnOk_whenEmailBelongsToSameUser() throws Exception {
        createUserAuth();

        mockMvc.perform(withContextPath(post(EMAIL_CHECK_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emailCheckBody(USER_ID, EMAIL)))
                .andExpect(status().isOk());
    }

    @Test
    void checkEmailAvailability_shouldReturnOk_whenEmailIsFree() throws Exception {
        createUserAuth();

        mockMvc.perform(withContextPath(post(EMAIL_CHECK_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emailCheckBody(OTHER_USER_ID, "free@example.com")))
                .andExpect(status().isOk());
    }

    @Test
    void checkEmailAvailability_shouldReturnUnauthorized_whenApiKeyIsMissing() throws Exception {
        mockMvc.perform(withContextPath(post(EMAIL_CHECK_URL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emailCheckBody(OTHER_USER_ID, EMAIL)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(API_KEY_REQUIRED_CODE));
    }

    private void createUserAuth() throws Exception {
        mockMvc.perform(withContextPath(post(INTERNAL_URL))
                        .header(CustomSecurityHttpHeaders.X_API_KEY, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCredentialsBody()))
                .andExpect(status().isOk());
    }

    private String emailCheckBody(Long userId, String email) {
        return """
                {"userId": %d, "email": "%s"}
                """.formatted(userId, email);
    }

    private MockHttpServletRequestBuilder withContextPath(MockHttpServletRequestBuilder requestBuilder) {
        return requestBuilder.contextPath(CONTEXT_PATH);
    }

    private String createCredentialsBody() {
        return """
                {
                  "registrationType": "AUTHORITY_REGISTRATION",
                  "userId": %d,
                  "login": "%s",
                  "email": "technical@example.com",
                  "generatePassword": true
                }
                """.formatted(USER_ID, LOGIN);
    }

    private String updateCredentialsBody() {
        return """
                {"userId": %d, "authEnabled": false}
                """.formatted(USER_ID);
    }
}
