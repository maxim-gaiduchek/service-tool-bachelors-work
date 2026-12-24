package ust.servicetool.service.root.controller.user;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ContactPersonControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/contact-people";
    }

    @Override
    protected String itemsPath() {
        return "$.contactPeople";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(contactPersonA, contactPersonB, contactPersonA3);
    }

    @Override
    protected String equalValuesSortKey() {
        return "deleted";
    }

    @Test
    void search_shouldFilterBySexes_whenSexesGiven() throws Exception {
        assertThat(searchIds(admin, "sexes", "FEMALE")).containsExactly(contactPersonB.getId());
        assertThat(searchIds(admin, "sexes", "MALE"))
                .containsExactlyInAnyOrderElementsOf(ids(contactPersonA, contactPersonA3));
    }

    @Test
    void search_shouldFilterByEmailIgnoringCase_whenEmailGiven() throws Exception {
        assertThat(searchIds(admin, "email", "CONTACT6")).containsExactly(contactPersonB.getId());
    }

    @Test
    void search_shouldFilterByPhone_whenPhoneGiven() throws Exception {
        assertThat(searchIds(admin, "phone", "555000005")).containsExactly(contactPersonA3.getId());
    }

    @Test
    void search_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedContactPerson.getId());
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES)).containsExactlyInAnyOrderElementsOf(
                ids(contactPersonA, contactPersonB, contactPersonA3, deletedContactPerson));
    }

    @Test
    void search_shouldFilterByCompanies_whenCompanyIdsGiven() throws Exception {
        assertThat(searchIds(admin, "companyIds", idParameter(companyA)))
                .containsExactlyInAnyOrderElementsOf(ids(contactPersonA, contactPersonA3));
    }

    @Test
    void search_shouldFilterByLocations_whenLocationIdsGiven() throws Exception {
        assertThat(searchIds(admin, "locationIds", idParameter(location2))).containsExactly(contactPersonB.getId());
        assertThat(searchIds(admin, "locationIds", idParameter(location1, location3)))
                .containsExactlyInAnyOrderElementsOf(ids(contactPersonA, contactPersonA3));
    }

    @Test
    void search_shouldSortByFullName_whenSortByFullNameGiven() throws Exception {
        assertSortOrder(admin, "fullName", ids(contactPersonA3, contactPersonB, contactPersonA));
    }

    @Test
    void search_shouldSortBySex_whenSortBySexGiven() throws Exception {
        assertSortOrder(admin, "sex", ids(contactPersonB, contactPersonA, contactPersonA3));
    }

    @Test
    void search_shouldSortByEmail_whenSortByEmailGiven() throws Exception {
        assertSortOrder(admin, "email", ids(contactPersonA3, contactPersonB, contactPersonA));
    }

    @Test
    void search_shouldSortByPhone_whenSortByPhoneGiven() throws Exception {
        assertSortOrder(admin, "phone", ids(contactPersonA3, contactPersonB, contactPersonA));
    }

    @Test
    void search_shouldSortByCompanyName_whenSortByCompanyGiven() throws Exception {
        assertSortOrder(admin, "company", ids(contactPersonB, contactPersonA, contactPersonA3));
    }

    @Test
    void search_shouldSortByFirstLocationName_whenSortByLocationGiven() throws Exception {
        assertSortOrder(admin, "location", ids(contactPersonA3, contactPersonB, contactPersonA));
    }

    @Test
    void search_shouldReturnAllContactPeople_whenWorkerRole() throws Exception {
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
