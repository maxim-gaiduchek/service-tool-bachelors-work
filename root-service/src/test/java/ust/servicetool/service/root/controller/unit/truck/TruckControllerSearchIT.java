package ust.servicetool.service.root.controller.unit.truck;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractCustomFieldsSearchIntegrationTest;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TruckControllerSearchIT extends AbstractCustomFieldsSearchIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/trucks";
    }

    @Override
    protected String itemsPath() {
        return "$.trucks";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(truck1, truck2, truck3);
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
        assertThat(searchIds(admin, "serialNumber", "truck-3")).containsExactly(truck1.getId());
        assertThat(searchIds(admin, "serialNumber", "_")).isEmpty();
    }

    @Test
    void search_shouldFilterByModel_whenModelGiven() throws Exception {
        assertThat(searchIds(admin, "model", "test model 2")).containsExactly(truck2.getId());
        assertThat(searchIds(admin, "model", "missing")).isEmpty();
    }

    @Test
    void search_shouldFilterByYearOfProduction_whenYearRangeGiven() throws Exception {
        assertThat(searchIds(admin, "yearOfProductionMin", "2022"))
                .containsExactlyInAnyOrderElementsOf(ids(truck1, truck2));
        assertThat(searchIds(admin, "yearOfProductionMax", "2022"))
                .containsExactlyInAnyOrderElementsOf(ids(truck2, truck3));
        assertThat(searchIds(admin, "yearOfProductionMin", "2022", "yearOfProductionMax", "2022"))
                .containsExactly(truck2.getId());
    }

    @Test
    void search_shouldFilterByOperatingHours_whenOperatingHoursRangeGiven() throws Exception {
        assertThat(searchIds(admin, "operatingHoursMin", "2000"))
                .containsExactlyInAnyOrderElementsOf(ids(truck1, truck2));
        assertThat(searchIds(admin, "operatingHoursMax", "2000"))
                .containsExactlyInAnyOrderElementsOf(ids(truck2, truck3));
    }

    @Test
    void search_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedTruck.getId());
        assertThat(searchIds(admin, "deleted", "false"))
                .containsExactlyInAnyOrderElementsOf(ids(truck1, truck2, truck3));
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES))
                .containsExactlyInAnyOrderElementsOf(ids(truck1, truck2, truck3, deletedTruck));
    }

    @Test
    void search_shouldFilterByModels_whenModelIdsGiven() throws Exception {
        assertThat(searchIds(admin, "modelIds", idParameter(truckModel1))).containsExactly(truck1.getId());
        assertThat(searchIds(admin, "modelIds", idParameter(truckModel2, truckModel3)))
                .containsExactlyInAnyOrderElementsOf(ids(truck2, truck3));
    }

    @Test
    void search_shouldFilterByManufacturers_whenManufacturerIdsGiven() throws Exception {
        assertThat(searchIds(admin, "manufacturerIds", idParameter(truckManufacturer2))).containsExactly(truck2.getId());
        assertThat(searchIds(admin, "manufacturerIds", idParameter(truckManufacturer1)))
                .containsExactlyInAnyOrderElementsOf(ids(truck1, truck3));
    }

    @Test
    void search_shouldFilterByEquipmentTypes_whenEquipmentTypeIdsGiven() throws Exception {
        assertThat(searchIds(admin, "equipmentTypeIds", idParameter(truckEquipmentType2)))
                .containsExactlyInAnyOrderElementsOf(ids(truck2, truck3));
    }

    @Test
    void search_shouldFilterByContracts_whenContractIdsGiven() throws Exception {
        assertThat(searchIds(admin, "contractIds", idParameter(contract1))).containsExactly(truck1.getId());
        assertThat(searchIds(admin, "contractIds", idParameter(contract1, contract2)))
                .containsExactlyInAnyOrderElementsOf(ids(truck1, truck2));
    }

    @Test
    void search_shouldFilterByLocations_whenLocationIdsGiven() throws Exception {
        assertThat(searchIds(admin, "locationIds", idParameter(location3))).containsExactly(truck3.getId());
    }

    @Test
    void search_shouldFilterByRegions_whenRegionIdsGiven() throws Exception {
        assertThat(searchIds(admin, "regionIds", idParameter(regionB)))
                .containsExactlyInAnyOrderElementsOf(ids(truck2, truck3));
    }

    @Test
    void search_shouldFilterByCompanies_whenCompanyIdsGiven() throws Exception {
        assertThat(searchIds(admin, "companyIds", idParameter(companyA)))
                .containsExactlyInAnyOrderElementsOf(ids(truck1, truck3));
    }

    @Test
    void search_shouldSortBySerialNumber_whenSortBySerialNumberGiven() throws Exception {
        assertSortOrder(admin, "serialNumber", ids(truck3, truck2, truck1));
    }

    @Test
    void search_shouldSortByModel_whenSortByModelGiven() throws Exception {
        assertSortOrder(admin, "model", ids(truck3, truck2, truck1));
    }

    @Test
    void search_shouldSortByYearOfProduction_whenSortByYearOfProductionGiven() throws Exception {
        assertSortOrder(admin, "yearOfProduction", ids(truck3, truck2, truck1));
    }

    @Test
    void search_shouldSortByOperatingHours_whenSortByOperatingHoursGiven() throws Exception {
        assertSortOrder(admin, "operatingHours", ids(truck3, truck2, truck1));
    }

    @Test
    void search_shouldSortByManufacturer_whenSortByManufacturerGiven() throws Exception {
        assertSortOrder(admin, "manufacturer", ids(truck2, truck1, truck3));
    }

    @Test
    void search_shouldSortByEquipmentTypeName_whenSortByEquipmentTypeGiven() throws Exception {
        assertSortOrder(admin, "equipmentType", ids(truck2, truck3, truck1));
    }

    @Test
    void search_shouldSortByContractNumber_whenSortByContractGiven() throws Exception {
        assertSortOrder(admin, "contract", ids(truck2, truck1, truck3));
    }

    @Test
    void search_shouldSortByLocation_whenSortByLocationGiven() throws Exception {
        assertSortOrder(admin, "location", ids(truck3, truck2, truck1));
    }

    @Test
    void search_shouldSortByRegion_whenSortByRegionGiven() throws Exception {
        assertSortOrder(admin, "region", ids(truck2, truck3, truck1));
    }

    @Test
    void search_shouldSortByCompany_whenSortByCompanyGiven() throws Exception {
        assertSortOrder(admin, "company", ids(truck2, truck1, truck3));
    }

    @Test
    void search_shouldReturnAllTrucks_whenUnrestrictedRole() throws Exception {
        assertThat(searchIds(manager)).containsExactlyInAnyOrderElementsOf(ids(truck1, truck2, truck3));
    }

    @Test
    void search_shouldReturnTrucksInOwnRegions_whenCoordinator() throws Exception {
        assertThat(searchIds(coordinatorA)).containsExactly(truck1.getId());
        assertThat(searchIds(coordinatorB)).containsExactlyInAnyOrderElementsOf(ids(truck2, truck3));
        assertThat(searchIds(coordinatorA, "regionIds", idParameter(regionB))).isEmpty();
    }

    @Test
    void search_shouldReturnTrucksOfOwnLocations_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactly(truck1.getId());
        assertThat(searchIds(contactPersonB)).containsExactly(truck2.getId());
        assertThat(searchIds(contactPersonA3)).containsExactly(truck3.getId());
        assertThat(searchIds(contactPersonA, "companyIds", idParameter(companyA))).containsExactly(truck1.getId());
    }

    @Test
    void search_shouldReturnNothing_whenUserHasNoRole() throws Exception {
        assertThat(searchIds(userWithoutRole)).isEmpty();
    }
}
