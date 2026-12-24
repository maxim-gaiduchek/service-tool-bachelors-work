package ust.servicetool.service.root.controller.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class UserControllerIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/root";
    private static final String SETTINGS_URL = CONTEXT_PATH + "/users/%d/settings";
    private static final String INVALID_DTO_CODE = "API-VLD-001";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private WorkerRepository workerRepository;

    private Worker worker;

    @BeforeEach
    void setUp() {
        var newWorker = createTestWorker(1, new ArrayList<>());
        newWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)));
        newWorker.setCurrentRole(Role.ROLE_SERVICE_COORDINATOR);
        worker = workerRepository.save(newWorker);
    }

    @Test
    void updateSettings_shouldReturnBadRequest_whenEmailIsInvalid() throws Exception {
        mockMvc.perform(asWorker(put(SETTINGS_URL.formatted(worker.getId())))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Settings",
                                  "lastName": "Worker",
                                  "email": "not-an-email",
                                  "phone": "+420777123456"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(INVALID_DTO_CODE));

        assertThat(workerRepository.findById(worker.getId()).orElseThrow().getEmail()).isEqualTo(worker.getEmail());
    }

    @Test
    void updateSettings_shouldReturnBadRequest_whenRequiredFieldsAreBlank() throws Exception {
        mockMvc.perform(asWorker(put(SETTINGS_URL.formatted(worker.getId())))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName": "", "lastName": "", "email": "", "phone": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(INVALID_DTO_CODE));

        assertThat(workerRepository.findById(worker.getId()).orElseThrow().getFirstName())
                .isEqualTo(worker.getFirstName());
    }

    private MockHttpServletRequestBuilder asWorker(MockHttpServletRequestBuilder requestBuilder) {
        var jwtAuthentication = JwtAuthentication.builder()
                .authenticated(true)
                .userId(worker.getId())
                .login("test-login")
                .roles(Set.copyOf(worker.getRoles()))
                .build();
        return requestBuilder
                .contextPath(CONTEXT_PATH)
                .with(authentication(jwtAuthentication));
    }
}
