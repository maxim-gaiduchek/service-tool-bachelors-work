package ust.servicetool.service.root.controller.general;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EquipmentTypeControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/general/units/equipment-types";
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
        return ids(truckEquipmentType1, truckEquipmentType2, attachmentEquipmentType1, attachmentEquipmentType2);
    }

    @Test
    void findAll_shouldFilterByUnitTypes_whenUnitTypesGiven() throws Exception {
        assertThat(searchIds(admin, "unitTypes", "ATTACHMENT"))
                .containsExactlyInAnyOrderElementsOf(ids(attachmentEquipmentType1, attachmentEquipmentType2));
        assertThat(searchIds(admin, "unitTypes", "TRUCK,ATTACHMENT"))
                .containsExactlyInAnyOrderElementsOf(defaultAdminResultIds());
    }

    @Test
    void findAll_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedEquipmentType.getId());
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES))
                .containsExactlyInAnyOrderElementsOf(ids(truckEquipmentType1, truckEquipmentType2, attachmentEquipmentType1,
                        attachmentEquipmentType2, deletedEquipmentType));
    }

    @Test
    void findAll_shouldSortByUnitType_whenSortByUnitTypeGiven() throws Exception {
        assertSortOrder(admin, "unitType",
                ids(attachmentEquipmentType1, attachmentEquipmentType2, truckEquipmentType1, truckEquipmentType2));
    }

    @Test
    void findAll_shouldSortByName_whenSortByNameGiven() throws Exception {
        assertSortOrder(admin, "name",
                ids(truckEquipmentType2, truckEquipmentType1, attachmentEquipmentType2, attachmentEquipmentType1));
    }

    @Test
    void findAll_shouldReturnNotDeletedRows_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactlyInAnyOrderElementsOf(defaultAdminResultIds());
    }
}
