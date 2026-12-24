package ust.servicetool.service.root.controller.location;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LocationControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/regions/locations";
    }

    @Override
    protected String itemsPath() {
        return "$.locations";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(location1, location2, location3);
    }

    @Override
    protected String equalValuesSortKey() {
        return "deleted";
    }

    @Test
    void search_shouldFilterByNameIgnoringCase_whenNameGiven() throws Exception {
        assertThat(searchIds(admin, "name", "test location 2")).containsExactly(location2.getId());
        assertThat(searchIds(admin, "name", "%")).isEmpty();
    }

    @Test
    void search_shouldFilterByAddress_whenAddressGiven() throws Exception {
        assertThat(searchIds(admin, "address", "ADDRESS 3")).containsExactly(location1.getId());
    }

    @Test
    void search_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedLocation.getId());
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES))
                .containsExactlyInAnyOrderElementsOf(ids(location1, location2, location3, deletedLocation));
    }

    @Test
    void search_shouldFilterByRegions_whenRegionIdsGiven() throws Exception {
        assertThat(searchIds(admin, "regionIds", idParameter(regionB)))
                .containsExactlyInAnyOrderElementsOf(ids(location2, location3));
        assertThat(searchIds(admin, "regionIds", idParameter(regionA, regionB)))
                .containsExactlyInAnyOrderElementsOf(ids(location1, location2, location3));
    }

    @Test
    void search_shouldFilterByCompanies_whenCompanyIdsGiven() throws Exception {
        assertThat(searchIds(admin, "companyIds", idParameter(companyA)))
                .containsExactlyInAnyOrderElementsOf(ids(location1, location3));
    }

    @Test
    void search_shouldCombineFilters_whenRegionAndCompanyGiven() throws Exception {
        assertThat(searchIds(admin, "regionIds", idParameter(regionB), "companyIds", idParameter(companyA)))
                .containsExactly(location3.getId());
    }

    @Test
    void search_shouldSortByName_whenSortByNameGiven() throws Exception {
        assertSortOrder(admin, "name", ids(location3, location2, location1));
    }

    @Test
    void search_shouldSortByAddress_whenSortByAddressGiven() throws Exception {
        assertSortOrder(admin, "address", ids(location3, location2, location1));
    }

    @Test
    void search_shouldSortByRegionName_whenSortByRegionGiven() throws Exception {
        assertSortOrder(admin, "region", ids(location2, location3, location1));
    }

    @Test
    void search_shouldSortByCompanyName_whenSortByCompanyGiven() throws Exception {
        assertSortOrder(admin, "company", ids(location2, location1, location3));
    }

    @Test
    void search_shouldReturnAllLocations_whenUnrestrictedRole() throws Exception {
        assertThat(searchIds(manager)).containsExactlyInAnyOrderElementsOf(ids(location1, location2, location3));
    }

    @Test
    void search_shouldReturnLocationsInOwnRegions_whenCoordinator() throws Exception {
        assertThat(searchIds(coordinatorA)).containsExactly(location1.getId());
        assertThat(searchIds(coordinatorB)).containsExactlyInAnyOrderElementsOf(ids(location2, location3));
        assertThat(searchIds(coordinatorA, "regionIds", idParameter(regionB))).isEmpty();
    }

    @Test
    void search_shouldReturnOnlyOwnLocations_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactly(location1.getId());
        assertThat(searchIds(contactPersonA3)).containsExactly(location3.getId());
        assertThat(searchIds(contactPersonA, "companyIds", idParameter(companyA))).containsExactly(location1.getId());
    }

    @Test
    void search_shouldReturnNothing_whenUserHasNoRole() throws Exception {
        assertThat(searchIds(userWithoutRole)).isEmpty();
    }
}
