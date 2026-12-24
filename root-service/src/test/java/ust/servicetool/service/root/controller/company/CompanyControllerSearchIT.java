package ust.servicetool.service.root.controller.company;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CompanyControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/companies";
    }

    @Override
    protected String itemsPath() {
        return "$.companies";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(companyA, companyB);
    }

    @Override
    protected String equalValuesSortKey() {
        return "deleted";
    }

    @Test
    void search_shouldFilterByNameIgnoringCase_whenNameGiven() throws Exception {
        assertThat(searchIds(admin, "name", "test company 1")).containsExactly(companyB.getId());
        assertThat(searchIds(admin, "name", "COMPANY")).containsExactlyInAnyOrderElementsOf(ids(companyA, companyB));
        assertThat(searchIds(admin, "name", "missing")).isEmpty();
    }

    @Test
    void search_shouldTreatLikeWildcardsLiterally_whenNameContainsWildcards() throws Exception {
        assertThat(searchIds(admin, "name", "%")).isEmpty();
        assertThat(searchIds(admin, "name", "TEST_COMPANY")).isEmpty();
    }

    @Test
    void search_shouldIgnoreBlankTextFilter_whenNameIsBlank() throws Exception {
        assertThat(searchIds(admin, "name", "  ")).containsExactlyInAnyOrderElementsOf(ids(companyA, companyB));
    }

    @Test
    void search_shouldFilterByAddress_whenAddressGiven() throws Exception {
        assertThat(searchIds(admin, "address", "address 2")).containsExactly(companyA.getId());
    }

    @Test
    void search_shouldFilterByRegistrationNumber_whenRegistrationNumberGiven() throws Exception {
        assertThat(searchIds(admin, "registrationNumber", "1111")).containsExactly(companyB.getId());
    }

    @Test
    void search_shouldFilterByDeletedFlag_whenDeletedGiven() throws Exception {
        assertThat(searchIds(admin, "deleted", "true")).containsExactly(deletedCompany.getId());
        assertThat(searchIds(admin, "deleted", "false")).containsExactlyInAnyOrderElementsOf(ids(companyA, companyB));
        assertThat(searchIds(admin, "deleted", ALL_DELETED_STATES))
                .containsExactlyInAnyOrderElementsOf(ids(companyA, companyB, deletedCompany));
    }

    @Test
    void search_shouldSortByName_whenSortByNameGiven() throws Exception {
        assertSortOrder(admin, "name", ids(companyB, companyA));
    }

    @Test
    void search_shouldSortByAddress_whenSortByAddressGiven() throws Exception {
        assertSortOrder(admin, "address", ids(companyB, companyA));
    }

    @Test
    void search_shouldSortByRegistrationNumber_whenSortByRegistrationNumberGiven() throws Exception {
        assertSortOrder(admin, "registrationNumber", ids(companyB, companyA));
    }

    @Test
    void search_shouldSortByDeletedFlag_whenSortByDeletedGiven() throws Exception {
        assertSortOrder(admin, "deleted", ids(companyA, companyB, deletedCompany), "deleted", ALL_DELETED_STATES);
    }

    @Test
    void search_shouldReturnAllCompanies_whenUnrestrictedRole() throws Exception {
        assertThat(searchIds(manager)).containsExactlyInAnyOrderElementsOf(ids(companyA, companyB));
    }

    @Test
    void search_shouldReturnCompaniesWithLocationInOwnRegions_whenCoordinator() throws Exception {
        assertThat(searchIds(coordinatorA)).containsExactly(companyA.getId());
        assertThat(searchIds(coordinatorB)).containsExactlyInAnyOrderElementsOf(ids(companyA, companyB));
    }

    @Test
    void search_shouldReturnOnlyOwnCompany_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactly(companyA.getId());
        assertThat(searchIds(contactPersonB)).containsExactly(companyB.getId());
    }

    @Test
    void search_shouldNotWidenAccess_whenRestrictedUserFiltersForeignIds() throws Exception {
        assertThat(searchIds(contactPersonA, "ids", idParameter(companyB))).isEmpty();
        assertThat(searchIds(coordinatorA, "name", "test company 1")).isEmpty();
    }

    @Test
    void search_shouldReturnNothing_whenUserHasNoRole() throws Exception {
        assertThat(searchIds(userWithoutRole)).isEmpty();
    }
}
