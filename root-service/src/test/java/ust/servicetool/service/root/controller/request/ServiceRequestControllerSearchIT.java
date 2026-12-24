package ust.servicetool.service.root.controller.request;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.service.root.controller.AbstractCustomFieldsSearchIntegrationTest;
import ust.servicetool.service.root.domain.avatar.repository.AvatarRepository;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ust.servicetool.service.root.domain.avatar.datafactory.AvatarTestData.createTestAvatar;

class ServiceRequestControllerSearchIT extends AbstractCustomFieldsSearchIntegrationTest {

    @Autowired
    private AvatarRepository avatarRepository;
    @Autowired
    private FileStorageService fileStorageService;

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/service-requests";
    }

    @Override
    protected String itemsPath() {
        return "$.serviceRequests";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(serviceRequest1, serviceRequest2, serviceRequest3);
    }

    @Override
    protected CustomFieldEntityType customFieldEntityType() {
        return CustomFieldEntityType.SERVICE_REQUEST;
    }

    @Test
    void search_shouldFilterByPreferredExecutionDate_whenDateRangeGiven() throws Exception {
        assertThat(searchIds(admin, "preferredExecutionDateMin", "2026-04-01"))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest1, serviceRequest2));
        assertThat(searchIds(admin, "preferredExecutionDateMax", "2026-04-01"))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest2, serviceRequest3));
    }

    @Test
    void search_shouldFilterByPreferredExecutionTime_whenTimeRangeGiven() throws Exception {
        assertThat(searchIds(admin, "preferredExecutionTimeMin", "12:00"))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest1, serviceRequest2));
        assertThat(searchIds(admin, "preferredExecutionTimeMax", "12:00"))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest2, serviceRequest3));
    }

    @Test
    void search_shouldFilterByRequestTypes_whenRequestTypeIdsGiven() throws Exception {
        assertThat(searchIds(admin, "requestTypeIds", idParameter(requestType1)))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest1, serviceRequest3));
    }

    @Test
    void search_shouldFilterByRequestStatuses_whenRequestStatusIdsGiven() throws Exception {
        assertThat(searchIds(admin, "requestStatusIds", idParameter(requestStatus2)))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest2, serviceRequest3));
    }

    @Test
    void search_shouldFilterByStatusGroups_whenRequestStatusGroupsGiven() throws Exception {
        assertThat(searchIds(admin, "requestStatusGroups", "PENDING"))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest2, serviceRequest3));
        assertThat(searchIds(admin, "requestStatusGroups", "SUCCESSFUL,CANCELED")).containsExactly(serviceRequest1.getId());
        assertThat(searchIds(admin, "requestStatusGroups", "POSTPONED")).isEmpty();
    }

    @Test
    void search_shouldFilterByUnitsWithoutDuplicates_whenUnitIdsGiven() throws Exception {
        assertThat(searchIds(admin, "unitIds", idParameter(attachment1))).containsExactly(serviceRequest1.getId());
        assertThat(searchIds(admin, "unitIds", idParameter(truck1, attachment1))).containsExactly(serviceRequest1.getId());
    }

    @Test
    void search_shouldFilterByUnitLocations_whenLocationIdsGiven() throws Exception {
        var content = search(admin, status().isOk(), "locationIds", idParameter(location1));

        assertThat(readIds(content)).containsExactly(serviceRequest1.getId());
        assertThat(JsonPath.<Number>read(content, "$.totalMatches").longValue()).isEqualTo(1);
    }

    @Test
    void search_shouldFilterByUnitRegions_whenRegionIdsGiven() throws Exception {
        assertThat(searchIds(admin, "regionIds", idParameter(regionB)))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest2, serviceRequest3));
    }

    @Test
    void search_shouldFilterByUnitCompanies_whenCompanyIdsGiven() throws Exception {
        assertThat(searchIds(admin, "companyIds", idParameter(companyA)))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest1, serviceRequest3));
    }

    @Test
    void search_shouldFilterByAuthors_whenCreatedByContactPersonIdsGiven() throws Exception {
        assertThat(searchIds(admin, "createdByContactPersonIds", idParameter(contactPersonB)))
                .containsExactly(serviceRequest2.getId());
    }

    @Test
    void search_shouldSortByPreferredExecutionDateTime_whenSortByPreferredExecutionDateTimeGiven() throws Exception {
        assertSortOrder(admin, "preferredExecutionDateTime", ids(serviceRequest3, serviceRequest2, serviceRequest1));
    }

    @Test
    void search_shouldSortByRequestTypeName_whenSortByRequestTypeGiven() throws Exception {
        assertSortOrder(admin, "requestType", ids(serviceRequest2, serviceRequest1, serviceRequest3));
    }

    @Test
    void search_shouldSortByRequestStatusName_whenSortByRequestStatusGiven() throws Exception {
        assertSortOrder(admin, "requestStatus", ids(serviceRequest2, serviceRequest3, serviceRequest1));
    }

    @Test
    void search_shouldSortByStatusGroup_whenSortByRequestStatusGroupGiven() throws Exception {
        assertSortOrder(admin, "requestStatusGroup", ids(serviceRequest2, serviceRequest3, serviceRequest1));
    }

    @Test
    void search_shouldSortByFirstUnitSerialNumber_whenSortByUnitGiven() throws Exception {
        assertSortOrder(admin, "unit", ids(serviceRequest1, serviceRequest3, serviceRequest2));
    }

    @Test
    void search_shouldSortByAuthorName_whenSortByCreatedByContactPersonGiven() throws Exception {
        assertSortOrder(admin, "createdByContactPerson", ids(serviceRequest3, serviceRequest2, serviceRequest1));
    }

    @Test
    void search_shouldReturnAllRequests_whenUnrestrictedRole() throws Exception {
        assertThat(searchIds(manager))
                .containsExactlyInAnyOrderElementsOf(ids(serviceRequest1, serviceRequest2, serviceRequest3));
    }

    @Test
    void search_shouldReturnRequestsForUnitsInOwnRegions_whenCoordinator() throws Exception {
        assertThat(searchIds(coordinatorA)).containsExactly(serviceRequest1.getId());
        assertThat(searchIds(coordinatorB)).containsExactlyInAnyOrderElementsOf(ids(serviceRequest2, serviceRequest3));
        assertThat(searchIds(coordinatorA, "regionIds", idParameter(regionB))).isEmpty();
    }

    @Test
    void search_shouldReturnRequestsForOwnLocations_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA)).containsExactly(serviceRequest1.getId());
        assertThat(searchIds(contactPersonB)).containsExactly(serviceRequest2.getId());
        assertThat(searchIds(contactPersonA3)).containsExactly(serviceRequest3.getId());
        assertThat(searchIds(contactPersonA, "companyIds", idParameter(companyA))).containsExactly(serviceRequest1.getId());
    }

    @Test
    void search_shouldReturnNothing_whenUserHasNoRole() throws Exception {
        assertThat(searchIds(userWithoutRole)).isEmpty();
    }

    @Test
    void search_shouldNotIncreaseQueries_whenEveryContactPersonHasAvatar() throws Exception {
        when(fileStorageService.getLink(anyString())).thenReturn("https://storage/avatar");
        avatarRepository.save(createTestAvatar(contactPersonA));
        avatarRepository.save(createTestAvatar(contactPersonB));
        avatarRepository.save(createTestAvatar(contactPersonA3));

        var queriesOfOneRow = countQueries(ids(serviceRequest1));
        var queriesOfAllRows = countQueries(defaultAdminResultIds());

        assertThat(queriesOfAllRows).isEqualTo(queriesOfOneRow);
        List<Object> avatars = JsonPath.read(search(admin, status().isOk()),
                itemsPath() + "[*].createdByContactPerson.avatars.ORIGINAL");
        assertThat(avatars).hasSize(3);
    }
}
