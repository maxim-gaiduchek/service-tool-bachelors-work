package ust.servicetool.service.root.controller.general;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchIntegrationTest;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ServiceRequestTypeControllerIT extends AbstractSearchIntegrationTest {

    private static final String TYPES_URL = CONTEXT_PATH + "/general/service-requests/types";

    @Override
    protected String searchUrl() {
        return TYPES_URL;
    }

    @Override
    protected String itemsPath() {
        return "$";
    }

    @Test
    void create_shouldUseDefaultFlags_whenFlagsAreNotSpecified() throws Exception {
        mockMvc.perform(as(admin, post(TYPES_URL))
                        .with(csrf())
                        .contextPath(CONTEXT_PATH)
                        .contentType("application/json")
                        .content("""
                                {"names": {"EN": "Inspection"}}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emergencyFlag").value(false))
                .andExpect(jsonPath("$.deleted").value(false));
    }
}
