package ust.servicetool.service.root.controller.general;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ModelControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/general/units/models";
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
        return ids(truckModel1, truckModel2, truckModel3, attachmentModel1, attachmentModel2);
    }

    @Test
    void findAll_shouldFilterByNameIgnoringCase_whenNameGiven() throws Exception {
        assertThat(searchIds(admin, "name", "test model 2")).containsExactly(truckModel2.getId());
        assertThat(searchIds(admin, "name", "%")).isEmpty();
    }

    @Test
    void findAll_shouldFilterByManufacturers_whenManufacturerIdsGiven() throws Exception {
        assertThat(searchIds(admin, "manufacturerIds", idParameter(truckManufacturer1)))
                .containsExactlyInAnyOrderElementsOf(ids(truckModel1, truckModel3));
        assertThat(searchIds(admin, "manufacturerIds", idParameter(truckManufacturer2, attachmentManufacturer2)))
                .containsExactlyInAnyOrderElementsOf(ids(truckModel2, attachmentModel2));
    }

    @Test
    void findAll_shouldFilterByManufacturerUnitTypes_whenUnitTypesGiven() throws Exception {
        assertThat(searchIds(admin, "unitTypes", "ATTACHMENT"))
                .containsExactlyInAnyOrderElementsOf(ids(attachmentModel1, attachmentModel2));
        assertThat(searchIds(admin, "unitTypes", "TRUCK,ATTACHMENT"))
                .containsExactlyInAnyOrderElementsOf(defaultAdminResultIds());
    }

    @Test
    void findAll_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedModel.getId());
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES)).containsExactlyInAnyOrderElementsOf(
                ids(truckModel1, truckModel2, truckModel3, attachmentModel1, attachmentModel2, deletedModel));
    }

    @Test
    void findAll_shouldSortByName_whenSortByNameGiven() throws Exception {
        assertSortOrder(admin, "name",
                ids(truckModel3, truckModel2, truckModel1, attachmentModel2, attachmentModel1));
    }

    @Test
    void findAll_shouldSortByManufacturerName_whenSortByManufacturerGiven() throws Exception {
        assertSortOrder(admin, "manufacturer",
                ids(truckModel2, truckModel1, truckModel3, attachmentModel2, attachmentModel1));
    }

    @Test
    void findAll_shouldSortByManufacturerUnitType_whenSortByUnitTypeGiven() throws Exception {
        assertSortOrder(admin, "unitType",
                ids(attachmentModel1, attachmentModel2, truckModel1, truckModel2, truckModel3));
    }

    @Test
    void findAll_shouldReturnNotDeletedModels_whenAnyRole() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactlyInAnyOrderElementsOf(defaultAdminResultIds());
        assertThat(searchIds(coordinatorA)).containsExactlyInAnyOrderElementsOf(defaultAdminResultIds());
    }
}
