package ust.servicetool.service.security.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserAuthRegistrationControllerIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/security";
    private static final String REGISTRATION_URL = CONTEXT_PATH + "/users/auth/registration";
    private static final String INVALID_DTO_CODE = "API-VLD-001";
    private static final String INVALID_CSRF_TOKEN_CODE = "SEC-AUTH-007";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerUser_shouldReturnBadRequest_whenPasswordIsTooShort() throws Exception {
        mockMvc.perform(withContextPath(post(REGISTRATION_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "any-registration-token", "password": "Short12"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(INVALID_DTO_CODE));
    }

    @Test
    void registerUser_shouldReturnBadRequest_whenPasswordContainsControlCharacters() throws Exception {
        mockMvc.perform(withContextPath(post(REGISTRATION_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "any-registration-token", "password": "Secure\\u0007Password"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(INVALID_DTO_CODE));
    }

    @Test
    void registerUser_shouldReturnBadRequest_whenPasswordIsTooLong() throws Exception {
        mockMvc.perform(withContextPath(post(REGISTRATION_URL))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "any-registration-token", "password": "%s"}
                                """.formatted("a".repeat(255))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(INVALID_DTO_CODE));
    }

    @Test
    void registerUser_shouldReturnForbidden_whenCsrfTokenIsMissing() throws Exception {
        mockMvc.perform(withContextPath(post(REGISTRATION_URL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "any-registration-token", "password": "SecurePassword123!"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(INVALID_CSRF_TOKEN_CODE));
    }

    private MockHttpServletRequestBuilder withContextPath(MockHttpServletRequestBuilder requestBuilder) {
        return requestBuilder.contextPath(CONTEXT_PATH);
    }
}
