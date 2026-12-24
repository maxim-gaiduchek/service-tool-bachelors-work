package ust.servicetool.service.root.controller.general;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceRequestTypeControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/general/service-requests/types";
    }

    @Override
    protected String itemsPath() {
        return "$";
    }

    @Override
    protected boolean paged() {
        return false;
    }

    @Override
    protected String equalValuesSortKey() {
        return "deleted";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(requestType1, requestType2);
    }

    @Test
    void findAll_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedRequestType.getId());
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES))
                .containsExactlyInAnyOrderElementsOf(ids(requestType1, requestType2, deletedRequestType));
    }

    @Test
    void findAll_shouldSortByName_whenSortByNameGiven() throws Exception {
        assertSortOrder(admin, "name", ids(requestType2, requestType1));
    }

    @Test
    void findAll_shouldReturnNotDeletedRows_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactlyInAnyOrderElementsOf(defaultAdminResultIds());
    }
}
