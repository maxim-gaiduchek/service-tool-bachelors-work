package ust.servicetool.service.root.controller.general;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchIntegrationTest;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ServiceRequestStatusControllerIT extends AbstractSearchIntegrationTest {

    private static final String STATUSES_URL = CONTEXT_PATH + "/general/service-requests/statuses";

    @Override
    protected String searchUrl() {
        return STATUSES_URL;
    }

    @Override
    protected String itemsPath() {
        return "$";
    }

    @Test
    void create_shouldUseDefaultFlags_whenFlagsAreNotSpecified() throws Exception {
        mockMvc.perform(as(admin, post(STATUSES_URL))
                        .with(csrf())
                        .contextPath(CONTEXT_PATH)
                        .contentType("application/json")
                        .content("""
                                {"names": {"EN": "Waiting for parts"}, "statusGroup": "PENDING"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaultFlag").value(false))
                .andExpect(jsonPath("$.emergencyFlag").value(false))
                .andExpect(jsonPath("$.deleted").value(false));
    }
}
