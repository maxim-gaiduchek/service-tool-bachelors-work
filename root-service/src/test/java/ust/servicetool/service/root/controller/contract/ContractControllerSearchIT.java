package ust.servicetool.service.root.controller.contract;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ContractControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/companies/contracts";
    }

    @Override
    protected String itemsPath() {
        return "$.contracts";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(contract1, contract2);
    }

    @Test
    void search_shouldFilterByContractNumberIgnoringCase_whenContractNumberGiven() throws Exception {
        assertThat(searchIds(admin, "contractNumber", "test-contract-1")).containsExactly(contract2.getId());
        assertThat(searchIds(admin, "contractNumber", "CONTRACT"))
                .containsExactlyInAnyOrderElementsOf(ids(contract1, contract2));
    }

    @Test
    void search_shouldFilterByOwnershipTypes_whenOwnershipTypesGiven() throws Exception {
        assertThat(searchIds(admin, "ownershipTypes", "SALE")).containsExactly(contract1.getId());
        assertThat(searchIds(admin, "ownershipTypes", "RENTAL,SALE"))
                .containsExactlyInAnyOrderElementsOf(ids(contract1, contract2));
        assertThat(searchIds(admin, "ownershipTypes", "RENTAL_WITH_BUYOUT")).isEmpty();
    }

    @Test
    void search_shouldFilterByContractStartDate_whenStartDateRangeGiven() throws Exception {
        assertThat(searchIds(admin, "contractStartDateMin", "2025-06-01")).containsExactly(contract1.getId());
        assertThat(searchIds(admin, "contractStartDateMin", "2026-01-01")).containsExactly(contract1.getId());
        assertThat(searchIds(admin, "contractStartDateMax", "2025-06-01")).containsExactly(contract2.getId());
        assertThat(searchIds(admin, "contractStartDateMax", "2025-01-01")).containsExactly(contract2.getId());
    }

    @Test
    void search_shouldFilterByContractEndDate_whenEndDateRangeGiven() throws Exception {
        assertThat(searchIds(admin, "contractEndDateMin", "2027-01-01")).containsExactly(contract1.getId());
        assertThat(searchIds(admin, "contractEndDateMin", "2027-12-31")).containsExactly(contract1.getId());
        assertThat(searchIds(admin, "contractEndDateMax", "2027-01-01")).containsExactly(contract2.getId());
        assertThat(searchIds(admin, "contractEndDateMax", "2026-06-30")).containsExactly(contract2.getId());
    }

    @Test
    void search_shouldFilterByCompanies_whenCompanyIdsGiven() throws Exception {
        assertThat(searchIds(admin, "companyIds", idParameter(companyA))).containsExactly(contract1.getId());
        assertThat(searchIds(admin, "companyIds", idParameter(deletedCompany))).isEmpty();
    }

    @Test
    void search_shouldSortByContractNumber_whenSortByContractNumberGiven() throws Exception {
        assertSortOrder(admin, "contractNumber", ids(contract2, contract1));
    }

    @Test
    void search_shouldSortByOwnershipType_whenSortByOwnershipTypeGiven() throws Exception {
        assertSortOrder(admin, "ownershipType", ids(contract2, contract1));
    }

    @Test
    void search_shouldSortByContractStartDate_whenSortByContractStartDateGiven() throws Exception {
        assertSortOrder(admin, "contractStartDate", ids(contract2, contract1));
    }

    @Test
    void search_shouldSortByContractEndDate_whenSortByContractEndDateGiven() throws Exception {
        assertSortOrder(admin, "contractEndDate", ids(contract2, contract1));
    }

    @Test
    void search_shouldSortByCompanyName_whenSortByCompanyGiven() throws Exception {
        assertSortOrder(admin, "company", ids(contract2, contract1));
    }

    @Test
    void search_shouldReturnAllContracts_whenUnrestrictedRole() throws Exception {
        assertThat(searchIds(manager)).containsExactlyInAnyOrderElementsOf(ids(contract1, contract2));
    }

    @Test
    void search_shouldReturnContractsOfCompaniesWithLocationInOwnRegions_whenCoordinator() throws Exception {
        assertThat(searchIds(coordinatorA)).containsExactly(contract1.getId());
        assertThat(searchIds(coordinatorB)).containsExactlyInAnyOrderElementsOf(ids(contract1, contract2));
    }

    @Test
    void search_shouldReturnOnlyOwnCompanyContracts_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactly(contract1.getId());
        assertThat(searchIds(contactPersonB)).containsExactly(contract2.getId());
        assertThat(searchIds(contactPersonA, "companyIds", idParameter(companyB))).isEmpty();
    }

    @Test
    void search_shouldReturnNothing_whenUserHasNoRole() throws Exception {
        assertThat(searchIds(userWithoutRole)).isEmpty();
    }
}
