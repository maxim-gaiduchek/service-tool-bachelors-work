package ust.servicetool.service.root.controller.location;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchIntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RegionControllerSearchIT extends AbstractSearchIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/regions";
    }

    @Override
    protected String itemsPath() {
        return "$";
    }

    @Test
    void getAll_shouldReturnNotDeletedRegionsSortedByName_whenUnrestrictedRole() throws Exception {
        assertThat(searchIds(admin)).containsExactlyElementsOf(ids(regionB, regionA));
        assertThat(searchIds(manager)).containsExactlyElementsOf(ids(regionB, regionA));
    }

    @Test
    void getAll_shouldReturnOwnRegions_whenCoordinator() throws Exception {
        assertThat(searchIds(coordinatorA)).containsExactly(regionA.getId());
        assertThat(searchIds(coordinatorB)).containsExactly(regionB.getId());
    }

    @Test
    void getAll_shouldReturnRegionsOfOwnLocations_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactly(regionA.getId());
        assertThat(searchIds(contactPersonB)).containsExactly(regionB.getId());
    }

    @Test
    void getAll_shouldReturnNothing_whenUserHasNoRole() throws Exception {
        assertThat(searchIds(userWithoutRole)).isEmpty();
    }

    @Test
    void getAll_shouldReturnUnauthorized_whenNotAuthenticated() throws Exception {
        search(null, status().isUnauthorized());
    }
}
