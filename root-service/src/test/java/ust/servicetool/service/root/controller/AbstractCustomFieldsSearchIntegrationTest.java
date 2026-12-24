package ust.servicetool.service.root.controller;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.repository.CustomFieldRepository;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ust.servicetool.service.root.domain.customfield.datafactory.CustomFieldTestData.createTestCustomField;

public abstract class AbstractCustomFieldsSearchIntegrationTest extends AbstractSearchEndpointIntegrationTest {

    private static final Set<Role> ALL_ROLES = EnumSet.allOf(Role.class);
    private static final String IDS = "ids";

    @Autowired
    private CustomFieldRepository customFieldRepository;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    protected abstract CustomFieldEntityType customFieldEntityType();

    @Test
    void search_shouldReturnCustomFieldsOfEveryRowInOrder_whenWorkerSearches() throws Exception {
        var ids = defaultAdminResultIds();
        saveCustomField(2, ids.get(0), ALL_ROLES);
        saveCustomField(1, ids.get(0), ALL_ROLES);
        saveCustomField(3, ids.get(1), ALL_ROLES);
        flushAndClear();

        var content = search(admin, status().isOk());

        assertThat(readCustomFieldKeys(content, ids.get(0))).containsExactly("TEST KEY 1", "TEST KEY 2");
        assertThat(readCustomFieldKeys(content, ids.get(1))).containsExactly("TEST KEY 3");
        assertThat(readCustomFields(content, ids.get(0)).getFirst()).containsKey("visibleRoles");
    }

    @Test
    void search_shouldReturnEmptyCustomFields_whenRowHasNone() throws Exception {
        assertThat(readCustomFields(search(admin, status().isOk()), defaultAdminResultIds().getFirst())).isEmpty();
    }

    @Test
    void search_shouldReturnOnlyVisibleCustomFields_whenClientSearches() throws Exception {
        var id = defaultAdminResultIds().getFirst();
        saveCustomField(1, id, Role.WORKER_ROLES);
        saveCustomField(2, id, ALL_ROLES);
        flushAndClear();

        var content = search(contactPersonA, status().isOk());

        assertThat(readCustomFieldKeys(content, id)).containsExactly("TEST KEY 2");
        assertThat(readCustomFields(content, id).getFirst().get("visibleRoles")).isNull();
        assertThat(content).doesNotContain("TEST VALUE 1");
    }

    @Test
    void search_shouldNotReturnCustomFieldsOfOtherEntityTypes_whenIdsAreEqual() throws Exception {
        var id = defaultAdminResultIds().getFirst();
        customFieldRepository.save(createTestCustomField(1, CustomFieldEntityType.COMPANY, id, ALL_ROLES));
        flushAndClear();

        assertThat(readCustomFields(search(admin, status().isOk()), id)).isEmpty();
    }

    @Test
    void search_shouldNotIncreaseQueries_whenMoreRowsAreReturned() throws Exception {
        var ids = defaultAdminResultIds();
        for (var i = 0; i < ids.size(); i++) {
            saveCustomField(i, ids.get(i), ALL_ROLES);
        }

        var queriesOfOneRow = countQueries(List.of(ids.getFirst()));
        var queriesOfAllRows = countQueries(ids);

        assertThat(queriesOfOneRow).isPositive();
        assertThat(queriesOfAllRows).isEqualTo(queriesOfOneRow);
    }

    protected long countQueries(List<Long> ids) throws Exception {
        flushAndClear();
        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        assertThat(searchIds(admin, IDS, String.join(",", ids.stream().map(String::valueOf).toList())))
                .hasSameSizeAs(ids);
        return statistics.getPrepareStatementCount();
    }

    protected void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private void saveCustomField(int index, Long entityId, Set<Role> visibleRoles) {
        customFieldRepository.save(createTestCustomField(index, customFieldEntityType(), entityId, visibleRoles));
    }

    private List<Map<String, Object>> readCustomFields(String content, Long id) {
        List<List<Map<String, Object>>> customFields = JsonPath.read(content,
                itemsPath() + "[?(@.id == " + id + ")].customFields");
        return customFields.getFirst();
    }

    private List<Object> readCustomFieldKeys(String content, Long id) {
        return readCustomFields(content, id).stream()
                .map(customField -> customField.get("key"))
                .toList();
    }
}
