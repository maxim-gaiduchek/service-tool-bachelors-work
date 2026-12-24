package ust.servicetool.service.root.controller.history;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.controller.AbstractSearchEndpointIntegrationTest;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ust.servicetool.service.root.domain.history.datafactory.HistoryTestData.createTestHistory;
import static ust.servicetool.service.root.domain.history.datafactory.HistoryTestData.createTestRestrictedHistory;

class HistoryControllerSearchIT extends AbstractSearchEndpointIntegrationTest {

    private static final String ENTITY_IDS = "entityIds";
    private static final String ENTITY_TYPES = "entityTypes";

    @Autowired
    private HistoryRepository historyRepository;

    private History truckCreation;
    private History truckUpdate;
    private History requestCreation;
    private History restrictedTruckDeletion;

    @BeforeEach
    void setUpHistory() {
        truckCreation = historyRepository.save(createTestHistory(HistoryEntityType.TRUCK, truck1.getId(),
                HistoryEntityType.CONTRACT, contract1.getId(), admin, HistoryOperationType.CREATE,
                HistoryAction.CREATE_TRUCK));
        truckUpdate = historyRepository.save(createTestHistory(HistoryEntityType.TRUCK, truck1.getId(), null, null,
                coordinatorA, HistoryOperationType.UPDATE, HistoryAction.UPDATE_TRUCK));
        requestCreation = historyRepository.save(createTestHistory(HistoryEntityType.SERVICE_REQUEST,
                serviceRequest1.getId(), null, null, contactPersonA, HistoryOperationType.CREATE,
                HistoryAction.CREATE_SERVICE_REQUEST));
        restrictedTruckDeletion = historyRepository.save(createTestRestrictedHistory(HistoryEntityType.TRUCK,
                truck2.getId(), null, HistoryOperationType.DELETE, HistoryAction.DELETE_TRUCK, Set.of(Role.ROLE_ADMIN)));
        entityManager.flush();
        entityManager.clear();
    }

    @Override
    protected String searchUrl() {
        return CONTEXT_PATH + "/history";
    }

    @Override
    protected String itemsPath() {
        return "$.histories";
    }

    @Override
    protected List<Long> defaultAdminResultIds() {
        return ids(truckCreation, truckUpdate, requestCreation, restrictedTruckDeletion);
    }

    @Test
    void find_shouldFilterByEntities_whenEntityIdsGiven() throws Exception {
        assertThat(searchIds(admin, ENTITY_IDS, idParameter(truck1)))
                .containsExactlyInAnyOrderElementsOf(ids(truckCreation, truckUpdate));
    }

    @Test
    void find_shouldFilterByEntityTypes_whenEntityTypesGiven() throws Exception {
        assertThat(searchIds(admin, ENTITY_TYPES, "SERVICE_REQUEST")).containsExactly(requestCreation.getId());
    }

    @Test
    void find_shouldFilterByLinkedEntities_whenLinkedEntityIdsGiven() throws Exception {
        assertThat(searchIds(admin, "linkedEntityIds", idParameter(contract1))).containsExactly(truckCreation.getId());
    }

    @Test
    void find_shouldFilterByLinkedEntityTypes_whenLinkedEntityTypesGiven() throws Exception {
        assertThat(searchIds(admin, "linkedEntityTypes", "CONTRACT")).containsExactly(truckCreation.getId());
        assertThat(searchIds(admin, "linkedEntityTypes", "LOCATION")).isEmpty();
    }

    @Test
    void find_shouldFilterByAuthors_whenCreatedByUserIdsGiven() throws Exception {
        assertThat(searchIds(admin, "createdByUserIds", idParameter(coordinatorA))).containsExactly(truckUpdate.getId());
        assertThat(searchIds(admin, "createdByUserIds", idParameter(admin, contactPersonA)))
                .containsExactlyInAnyOrderElementsOf(ids(truckCreation, requestCreation));
    }

    @Test
    void find_shouldFilterByOperationTypes_whenOperationTypesGiven() throws Exception {
        assertThat(searchIds(admin, "operationTypes", "UPDATE")).containsExactly(truckUpdate.getId());
        assertThat(searchIds(admin, "operationTypes", "CREATE,DELETE"))
                .containsExactlyInAnyOrderElementsOf(ids(truckCreation, requestCreation, restrictedTruckDeletion));
    }

    @Test
    void find_shouldFilterByActions_whenActionsGiven() throws Exception {
        assertThat(searchIds(admin, "actions", "DELETE_TRUCK")).containsExactly(restrictedTruckDeletion.getId());
    }

    @Test
    void find_shouldSortByAuthorName_whenSortByCreatedByGiven() throws Exception {
        assertSortOrder(admin, "createdBy", ids(requestCreation, truckUpdate, truckCreation, restrictedTruckDeletion));
    }

    @Test
    void find_shouldSortByOperationType_whenSortByOperationTypeGiven() throws Exception {
        assertSortOrder(admin, "operationType",
                ids(truckCreation, requestCreation, restrictedTruckDeletion, truckUpdate));
    }

    @Test
    void find_shouldSortByAction_whenSortByActionGiven() throws Exception {
        assertSortOrder(admin, "action", ids(requestCreation, truckCreation, restrictedTruckDeletion, truckUpdate));
    }

    @Test
    void find_shouldHideRestrictedRows_whenCurrentRoleIsNotVisibleRole() throws Exception {
        assertThat(searchIds(manager, ENTITY_IDS, idParameter(truck2), ENTITY_TYPES, "TRUCK")).isEmpty();
        assertThat(searchIds(admin, ENTITY_IDS, idParameter(truck2), ENTITY_TYPES, "TRUCK"))
                .containsExactly(restrictedTruckDeletion.getId());
    }

    @Test
    void find_shouldReturnEntityHistory_whenCoordinatorHasAccessToEntity() throws Exception {
        assertThat(searchIds(coordinatorA, ENTITY_IDS, idParameter(truck1), ENTITY_TYPES, "TRUCK"))
                .containsExactlyInAnyOrderElementsOf(ids(truckCreation, truckUpdate));
    }

    @Test
    void find_shouldReturnForbidden_whenCoordinatorRequestsForeignOrUnscopedHistory() throws Exception {
        search(coordinatorA, status().isForbidden(), ENTITY_IDS, idParameter(truck2), ENTITY_TYPES, "TRUCK");
        search(coordinatorA, status().isForbidden(), ENTITY_IDS, idParameter(truck1, truck2), ENTITY_TYPES, "TRUCK");
        search(coordinatorA, status().isForbidden());
        search(coordinatorA, status().isForbidden(), "createdByUserIds", idParameter(coordinatorA));
        search(coordinatorA, status().isForbidden(), ENTITY_IDS, idParameter(truck1), ENTITY_TYPES, "TRUCK,CONTRACT");
    }

    @Test
    void find_shouldReturnOwnRequestHistoryOnly_whenContactPerson() throws Exception {
        assertThat(searchIds(contactPersonA, ENTITY_IDS, idParameter(serviceRequest1), ENTITY_TYPES, "SERVICE_REQUEST"))
                .containsExactly(requestCreation.getId());
        search(contactPersonB, status().isForbidden(), ENTITY_IDS, idParameter(serviceRequest1),
                ENTITY_TYPES, "SERVICE_REQUEST");
        search(contactPersonA, status().isForbidden(), ENTITY_IDS, idParameter(truck1), ENTITY_TYPES, "TRUCK");
    }

    @Test
    void find_shouldReturnForbidden_whenUserHasNoRole() throws Exception {
        search(userWithoutRole, status().isForbidden(), ENTITY_IDS, idParameter(truck1), ENTITY_TYPES, "TRUCK");
    }
}
