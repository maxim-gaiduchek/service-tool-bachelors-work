package ust.servicetool.service.root.controller.unit.attachment;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractCustomFieldsSearchIntegrationTest;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AttachmentControllerSearchIT extends AbstractCustomFieldsSearchIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/trucks/attachments";
    }

    @Override
    protected String itemsPath() {
        return "$.attachments";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(attachment1, attachment2);
    }

    @Override
    protected String equalValuesSortKey() {
        return "deleted";
    }

    @Override
    protected CustomFieldEntityType customFieldEntityType() {
        return CustomFieldEntityType.UNIT;
    }

    @Test
    void search_shouldFilterBySerialNumberIgnoringCase_whenSerialNumberGiven() throws Exception {
        assertThat(searchIds(admin, "serialNumber", "attachment-1")).containsExactly(attachment2.getId());
    }

    @Test
    void search_shouldFilterByModel_whenModelGiven() throws Exception {
        assertThat(searchIds(admin, "model", "MODEL 5")).containsExactly(attachment1.getId());
    }

    @Test
    void search_shouldFilterByYearOfProduction_whenYearRangeGiven() throws Exception {
        assertThat(searchIds(admin, "yearOfProductionMin", "2022")).containsExactly(attachment1.getId());
        assertThat(searchIds(admin, "yearOfProductionMax", "2021")).containsExactly(attachment2.getId());
    }

    @Test
    void search_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedAttachment.getId());
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES))
                .containsExactlyInAnyOrderElementsOf(ids(attachment1, attachment2, deletedAttachment));
    }

    @Test
    void search_shouldFilterByModels_whenModelIdsGiven() throws Exception {
        assertThat(searchIds(admin, "modelIds", idParameter(attachmentModel2))).containsExactly(attachment2.getId());
    }

    @Test
    void search_shouldFilterByManufacturers_whenManufacturerIdsGiven() throws Exception {
        assertThat(searchIds(admin, "manufacturerIds", idParameter(attachmentManufacturer1)))
                .containsExactly(attachment1.getId());
    }

    @Test
    void search_shouldFilterByEquipmentTypes_whenEquipmentTypeIdsGiven() throws Exception {
        assertThat(searchIds(admin, "equipmentTypeIds", idParameter(attachmentEquipmentType2)))
                .containsExactly(attachment2.getId());
    }

    @Test
    void search_shouldFilterByContracts_whenContractIdsGiven() throws Exception {
        assertThat(searchIds(admin, "contractIds", idParameter(contract1))).containsExactly(attachment1.getId());
        assertThat(searchIds(admin, "contractIds", idParameter(contract2))).isEmpty();
    }

    @Test
    void search_shouldFilterByLocations_whenLocationIdsGiven() throws Exception {
        assertThat(searchIds(admin, "locationIds", idParameter(location2))).containsExactly(attachment2.getId());
    }

    @Test
    void search_shouldFilterByRegions_whenRegionIdsGiven() throws Exception {
        assertThat(searchIds(admin, "regionIds", idParameter(regionA))).containsExactly(attachment1.getId());
    }

    @Test
    void search_shouldFilterByCompanies_whenCompanyIdsGiven() throws Exception {
        assertThat(searchIds(admin, "companyIds", idParameter(companyB))).containsExactly(attachment2.getId());
    }

    @Test
    void search_shouldFilterByTrucks_whenTruckIdsGiven() throws Exception {
        assertThat(searchIds(admin, "truckIds", idParameter(truck1))).containsExactly(attachment1.getId());
        assertThat(searchIds(admin, "truckIds", idParameter(truck3))).isEmpty();
    }

    @Test
    void search_shouldSortBySerialNumber_whenSortBySerialNumberGiven() throws Exception {
        assertSortOrder(admin, "serialNumber", ids(attachment2, attachment1));
    }

    @Test
    void search_shouldSortByModel_whenSortByModelGiven() throws Exception {
        assertSortOrder(admin, "model", ids(attachment2, attachment1));
    }

    @Test
    void search_shouldSortByYearOfProduction_whenSortByYearOfProductionGiven() throws Exception {
        assertSortOrder(admin, "yearOfProduction", ids(attachment2, attachment1));
    }

    @Test
    void search_shouldSortByManufacturer_whenSortByManufacturerGiven() throws Exception {
        assertSortOrder(admin, "manufacturer", ids(attachment2, attachment1));
    }

    @Test
    void search_shouldSortByEquipmentType_whenSortByEquipmentTypeGiven() throws Exception {
        assertSortOrder(admin, "equipmentType", ids(attachment2, attachment1));
    }

    @Test
    void search_shouldSortByContractNumber_whenSortByContractGiven() throws Exception {
        assertSortOrder(admin, "contract", ids(attachment1, attachment2));
    }

    @Test
    void search_shouldSortByLocation_whenSortByLocationGiven() throws Exception {
        assertSortOrder(admin, "location", ids(attachment2, attachment1));
    }

    @Test
    void search_shouldSortByRegion_whenSortByRegionGiven() throws Exception {
        assertSortOrder(admin, "region", ids(attachment2, attachment1));
    }

    @Test
    void search_shouldSortByCompany_whenSortByCompanyGiven() throws Exception {
        assertSortOrder(admin, "company", ids(attachment2, attachment1));
    }

    @Test
    void search_shouldSortByTruckSerialNumber_whenSortByTruckGiven() throws Exception {
        assertSortOrder(admin, "truck", ids(attachment2, attachment1));
    }

    @Test
    void search_shouldReturnAllAttachments_whenUnrestrictedRole() throws Exception {
        assertThat(searchIds(manager)).containsExactlyInAnyOrderElementsOf(ids(attachment1, attachment2));
    }

    @Test
    void search_shouldReturnAttachmentsInOwnRegions_whenCoordinator() throws Exception {
        assertThat(searchIds(coordinatorA)).containsExactly(attachment1.getId());
        assertThat(searchIds(coordinatorB)).containsExactly(attachment2.getId());
    }

    @Test
    void search_shouldReturnAttachmentsOfOwnLocations_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactly(attachment1.getId());
        assertThat(searchIds(contactPersonB)).containsExactly(attachment2.getId());
        assertThat(searchIds(contactPersonA3)).isEmpty();
    }

    @Test
    void search_shouldReturnNothing_whenUserHasNoRole() throws Exception {
        assertThat(searchIds(userWithoutRole)).isEmpty();
    }
}
