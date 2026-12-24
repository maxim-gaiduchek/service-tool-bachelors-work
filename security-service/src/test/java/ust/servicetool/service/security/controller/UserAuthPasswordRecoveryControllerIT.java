package ust.servicetool.service.security.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.recovery.repository.PasswordRecoveryTokenRepository;
import ust.servicetool.service.security.notification.service.NotificationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ust.servicetool.service.security.domain.auth.datafactory.UserAuthTestData.createTestUserAuth;

class UserAuthPasswordRecoveryControllerIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/security";
    private static final String REQUEST_URL = CONTEXT_PATH + "/users/auth/password-recovery";
    private static final String RESET_URL = REQUEST_URL + "/reset";

    private static final String NOT_EXISTING_EMAIL = "not-existing@example.com";
    private static final String PASSWORD = "SecurePassword123!";
    private static final String INVALID_DTO_CODE = "API-VLD-001";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserAuthRepository userAuthRepository;
    @Autowired
    private PasswordRecoveryTokenRepository passwordRecoveryTokenRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private NotificationService notificationService;

    private UserAuth enabledUserAuth;
    private UserAuth disabledUserAuth;

    @BeforeEach
    void setUp() {
        passwordRecoveryTokenRepository.deleteAll();
        userAuthRepository.deleteAll();

        enabledUserAuth = userAuthRepository.save(createTestUserAuth(1, true, passwordEncoder.encode(PASSWORD)));
        disabledUserAuth = userAuthRepository.save(createTestUserAuth(2, false));
    }

    @Test
    void createRequest_shouldReturnSameEmptyOkResponse_whenEmailExistsOrNot() throws Exception {
        var existingEmailBody = performRecoveryRequest(enabledUserAuth.getEmail());
        var notExistingEmailBody = performRecoveryRequest(NOT_EXISTING_EMAIL);
        var disabledUserEmailBody = performRecoveryRequest(disabledUserAuth.getEmail());

        assertThat(notExistingEmailBody).isEqualTo(existingEmailBody);
        assertThat(disabledUserEmailBody).isEqualTo(existingEmailBody);
        assertThat(passwordRecoveryTokenRepository.findAll()).hasSize(1);
        verify(notificationService).sendPasswordRecovery(any());
    }

    @Test
    void createRequest_shouldNotSendEmail_whenEmailDoesNotExist() throws Exception {
        performRecoveryRequest(NOT_EXISTING_EMAIL);

        assertThat(passwordRecoveryTokenRepository.findAll()).isEmpty();
        verifyNoInteractions(notificationService);
    }

    @Test
    void setNewPassword_shouldReturnBadRequest_whenPasswordIsTooShort() throws Exception {
        mockMvc.perform(withContextPath(post(RESET_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "any-recovery-token", "password": "Short12"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(INVALID_DTO_CODE));
    }

    @Test
    void setNewPassword_shouldReturnBadRequest_whenPasswordContainsControlCharacters() throws Exception {
        mockMvc.perform(withContextPath(post(RESET_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "any-recovery-token", "password": "Secure\\u0007Password"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(INVALID_DTO_CODE));
    }

    private String performRecoveryRequest(String email) throws Exception {
        return mockMvc.perform(withContextPath(post(REQUEST_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(content().string(""))
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private MockHttpServletRequestBuilder withContextPath(MockHttpServletRequestBuilder requestBuilder) {
        return requestBuilder.contextPath(CONTEXT_PATH);
    }
}
