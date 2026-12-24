package ust.servicetool.service.security.configuration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;
import ust.servicetool.common.services.exception.handler.CustomAccessDeniedHandler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityConfigurationIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/security";
    private static final String PROTECTED_URL = CONTEXT_PATH + "/users/protected-resource";
    private static final String LOGIN_URL = CONTEXT_PATH + "/auth/login";

    private static final String INVALID_TOKEN_CODE = "SEC-AUTH-001";
    private static final String TOKEN_REQUIRED_CODE = "SEC-AUTH-003";
    private static final String ACCESS_DENIED_CODE = "SEC-AUTH-004";
    private static final String INVALID_CSRF_TOKEN_CODE = "SEC-AUTH-007";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CustomAccessDeniedHandler customAccessDeniedHandler;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void accessDeniedHandler_shouldReturnAccessDenied_whenExceptionIsNotCsrfRelated() throws Exception {
        var response = new MockHttpServletResponse();

        customAccessDeniedHandler.handle(new MockHttpServletRequest(), response,
                new AccessDeniedException("Access denied"));

        assertThat(response.getStatus()).isEqualTo(HttpStatus.FORBIDDEN.value());
        assertThat(response.getContentType()).isEqualTo(MediaType.APPLICATION_JSON_VALUE);
        assertThat(objectMapper.readTree(response.getContentAsString()).path("code").asText())
                .isEqualTo(ACCESS_DENIED_CODE);
    }

    @Test
    void filterChain_shouldReturnTokenRequired_whenProtectedEndpointIsRequestedWithoutToken() throws Exception {
        mockMvc.perform(withContextPath(get(PROTECTED_URL)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(TOKEN_REQUIRED_CODE));
    }

    @Test
    void filterChain_shouldReturnInvalidToken_whenTokenIsMalformed() throws Exception {
        mockMvc.perform(withContextPath(get(PROTECTED_URL))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer malformed-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(INVALID_TOKEN_CODE));
    }

    @Test
    void filterChain_shouldReturnInvalidCsrfToken_whenCsrfTokenIsInvalid() throws Exception {
        mockMvc.perform(withContextPath(post(LOGIN_URL))
                        .with(csrf().useInvalidToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login": "login", "password": "password"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(INVALID_CSRF_TOKEN_CODE));
    }

    private MockHttpServletRequestBuilder withContextPath(MockHttpServletRequestBuilder requestBuilder) {
        return requestBuilder.contextPath(CONTEXT_PATH);
    }
}
