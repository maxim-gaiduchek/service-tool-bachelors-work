package ust.servicetool.service.root.controller.general;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ManufacturerControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/general/units/manufacturers";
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
        return ids(truckManufacturer1, truckManufacturer2, attachmentManufacturer1, attachmentManufacturer2);
    }

    @Test
    void findAll_shouldFilterByNameIgnoringCase_whenNameGiven() throws Exception {
        assertThat(searchIds(admin, "name", "test manufacturer 1")).containsExactly(truckManufacturer2.getId());
        assertThat(searchIds(admin, "name", "%")).isEmpty();
    }

    @Test
    void findAll_shouldFilterByUnitTypes_whenUnitTypesGiven() throws Exception {
        assertThat(searchIds(admin, "unitTypes", "ATTACHMENT"))
                .containsExactlyInAnyOrderElementsOf(ids(attachmentManufacturer1, attachmentManufacturer2));
    }

    @Test
    void findAll_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedManufacturer.getId());
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES))
                .containsExactlyInAnyOrderElementsOf(ids(truckManufacturer1, truckManufacturer2, attachmentManufacturer1,
                        attachmentManufacturer2, deletedManufacturer));
    }

    @Test
    void findAll_shouldSortByName_whenSortByNameGiven() throws Exception {
        assertSortOrder(admin, "name",
                ids(truckManufacturer2, truckManufacturer1, attachmentManufacturer2, attachmentManufacturer1));
    }

    @Test
    void findAll_shouldSortByUnitType_whenSortByUnitTypeGiven() throws Exception {
        assertSortOrder(admin, "unitType",
                ids(attachmentManufacturer1, attachmentManufacturer2, truckManufacturer1, truckManufacturer2));
    }

    @Test
    void findAll_shouldReturnNotDeletedRows_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactlyInAnyOrderElementsOf(defaultAdminResultIds());
    }
}
