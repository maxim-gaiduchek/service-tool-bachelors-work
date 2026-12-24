package ust.servicetool.service.root.controller.user;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class WorkerControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/workers";
    }

    @Override
    protected String itemsPath() {
        return "$.workers";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(admin, manager, coordinatorA, coordinatorB);
    }

    @Override
    protected String equalValuesSortKey() {
        return "deleted";
    }

    @Test
    void search_shouldFilterBySexes_whenSexesGiven() throws Exception {
        assertThat(searchIds(admin, "sexes", "MALE")).containsExactlyInAnyOrderElementsOf(ids(manager, coordinatorB));
        assertThat(searchIds(admin, "sexes", "FEMALE")).containsExactlyInAnyOrderElementsOf(ids(admin, coordinatorA));
        assertThat(searchIds(admin, "sexes", "UNDEFINED")).isEmpty();
    }

    @Test
    void search_shouldFilterByEmailIgnoringCase_whenEmailGiven() throws Exception {
        assertThat(searchIds(admin, "email", "WORKER3@")).containsExactly(manager.getId());
    }

    @Test
    void search_shouldFilterByPhone_whenPhoneGiven() throws Exception {
        assertThat(searchIds(admin, "phone", "777000001")).containsExactly(coordinatorB.getId());
    }

    @Test
    void search_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedWorker.getId());
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES))
                .containsExactlyInAnyOrderElementsOf(ids(admin, manager, coordinatorA, coordinatorB, deletedWorker));
    }

    @Test
    void search_shouldFilterByRegions_whenRegionIdsGiven() throws Exception {
        assertThat(searchIds(admin, "regionIds", idParameter(regionA))).containsExactly(coordinatorA.getId());
        assertThat(searchIds(admin, "regionIds", idParameter(regionA, regionB)))
                .containsExactlyInAnyOrderElementsOf(ids(coordinatorA, coordinatorB));
    }

    @Test
    void search_shouldFilterByRoles_whenRolesGiven() throws Exception {
        assertThat(searchIds(admin, "roles", "ROLE_SERVICE_MANAGER")).containsExactly(manager.getId());
        assertThat(searchIds(admin, "roles", "ROLE_ADMIN,ROLE_SERVICE_MANAGER"))
                .containsExactlyInAnyOrderElementsOf(ids(admin, manager));
    }

    @Test
    void search_shouldSortByFullName_whenSortByFullNameGiven() throws Exception {
        assertSortOrder(admin, "fullName", ids(coordinatorB, coordinatorA, manager, admin));
    }

    @Test
    void search_shouldSortBySex_whenSortBySexGiven() throws Exception {
        assertSortOrder(admin, "sex", ids(admin, coordinatorA, manager, coordinatorB));
    }

    @Test
    void search_shouldSortByEmail_whenSortByEmailGiven() throws Exception {
        assertSortOrder(admin, "email", ids(coordinatorB, coordinatorA, manager, admin));
    }

    @Test
    void search_shouldSortByPhone_whenSortByPhoneGiven() throws Exception {
        assertSortOrder(admin, "phone", ids(coordinatorB, coordinatorA, manager, admin));
    }

    @Test
    void search_shouldSortByFirstRegionName_whenSortByRegionGiven() throws Exception {
        assertSortOrder(admin, "region", ids(coordinatorB, coordinatorA, admin, manager));
    }

    @Test
    void search_shouldSortByRole_whenSortByRoleGiven() throws Exception {
        assertSortOrder(admin, "role", ids(admin, coordinatorA, coordinatorB, manager));
    }

    @Test
    void search_shouldReturnAllWorkers_whenWorkerRole() throws Exception {
        assertThat(searchIds(manager)).containsExactlyInAnyOrderElementsOf(defaultAdminResultIds());
        assertThat(searchIds(coordinatorA)).containsExactlyInAnyOrderElementsOf(defaultAdminResultIds());
    }

    @Test
    void search_shouldReturnForbidden_whenContactPerson() throws Exception {
        search(contactPersonA, status().isForbidden());
    }

    @Test
    void search_shouldReturnForbidden_whenUserHasNoRole() throws Exception {
        search(userWithoutRole, status().isForbidden());
    }
}
