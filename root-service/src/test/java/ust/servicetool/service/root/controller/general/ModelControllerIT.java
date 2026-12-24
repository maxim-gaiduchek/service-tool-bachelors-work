package ust.servicetool.service.root.controller.general;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchIntegrationTest;
import ust.servicetool.service.root.domain.user.User;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ModelControllerIT extends AbstractSearchIntegrationTest {

    private static final String MODELS_URL = CONTEXT_PATH + "/general/units/models";

    @Override
    protected String searchUrl() {
        return MODELS_URL;
    }

    @Override
    protected String itemsPath() {
        return "$";
    }

    @Test
    void create_shouldReturnModelWithManufacturer_whenAdmin() throws Exception {
        mockMvc.perform(as(admin, post(MODELS_URL))
                        .with(csrf())
                        .contextPath(CONTEXT_PATH)
                        .contentType("application/json")
                        .content(modelBody("NEW MODEL", truckManufacturer1.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("NEW MODEL"))
                .andExpect(jsonPath("$.deleted").value(false))
                .andExpect(jsonPath("$.manufacturer.id").value(truckManufacturer1.getId()));
    }

    @Test
    void create_shouldReturnBadRequest_whenNameIsBlankOrManufacturerMissing() throws Exception {
        mockMvc.perform(as(admin, post(MODELS_URL))
                        .with(csrf())
                        .contextPath(CONTEXT_PATH)
                        .contentType("application/json")
                        .content("{\"name\": \" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("API-VLD-001"));
    }

    @Test
    void writes_shouldReturnForbidden_whenNotAdmin() throws Exception {
        for (User user : new User[]{manager, coordinatorA, contactPersonA}) {
            mockMvc.perform(as(user, post(MODELS_URL))
                            .with(csrf())
                            .contextPath(CONTEXT_PATH)
                            .contentType("application/json")
                            .content(modelBody("NEW MODEL", truckManufacturer1.getId())))
                    .andExpect(status().isForbidden());
            mockMvc.perform(as(user, put(MODELS_URL + "/" + truckModel1.getId()))
                            .with(csrf())
                            .contextPath(CONTEXT_PATH)
                            .contentType("application/json")
                            .content(modelBody("NEW MODEL", truckManufacturer1.getId())))
                    .andExpect(status().isForbidden());
            mockMvc.perform(as(user, delete(MODELS_URL + "/" + truckModel1.getId()))
                            .with(csrf())
                            .contextPath(CONTEXT_PATH))
                    .andExpect(status().isForbidden());
            mockMvc.perform(as(user, get(MODELS_URL + "/" + truckModel1.getId()))
                            .contextPath(CONTEXT_PATH))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void get_shouldReturnModel_whenAdmin() throws Exception {
        mockMvc.perform(as(admin, get(MODELS_URL + "/" + truckModel1.getId()))
                        .contextPath(CONTEXT_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(truckModel1.getName()))
                .andExpect(jsonPath("$.manufacturer.name").value(truckManufacturer1.getName()));
    }

    @Test
    void delete_shouldKeepModelOnUnits_whenAdmin() throws Exception {
        mockMvc.perform(as(admin, delete(MODELS_URL + "/" + truckModel1.getId()))
                        .with(csrf())
                        .contextPath(CONTEXT_PATH))
                .andExpect(status().isOk());

        mockMvc.perform(as(admin, get(CONTEXT_PATH + "/trucks/" + truck1.getId()))
                        .contextPath(CONTEXT_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model.id").value(truckModel1.getId()))
                .andExpect(jsonPath("$.model.deleted").value(true));
    }

    private static String modelBody(String name, Long manufacturerId) {
        return """
                {"name": "%s", "description": "Description", "manufacturer": {"id": %d}}
                """.formatted(name, manufacturerId);
    }
}
