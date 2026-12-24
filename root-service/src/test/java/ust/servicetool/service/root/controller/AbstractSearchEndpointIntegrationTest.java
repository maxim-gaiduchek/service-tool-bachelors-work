package ust.servicetool.service.root.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public abstract class AbstractSearchEndpointIntegrationTest extends AbstractSearchIntegrationTest {

    private static final LocalDate TODAY = LocalDate.now(ZoneOffset.UTC);

    protected abstract List<Long> defaultAdminResultIds();

    protected boolean paged() {
        return true;
    }

    protected String equalValuesSortKey() {
        return null;
    }

    @Test
    void search_shouldReturnDefaultResultOrderedByCreationDescending_whenNoParameters() throws Exception {
        var result = searchIds(admin);

        assertThat(result).containsExactlyElementsOf(sortedDescending(defaultAdminResultIds()));
    }

    @Test
    void search_shouldReturnOnlyGivenIds_whenIdsGiven() throws Exception {
        var expected = sortedDescending(defaultAdminResultIds()).subList(0, 2);

        var result = searchIds(admin, "ids", joinIds(expected));

        assertThat(result).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    void search_shouldFilterByCreationDate_whenCreatedAtRangeGiven() throws Exception {
        var all = defaultAdminResultIds();

        assertThat(searchIds(admin, "createdAtMin", TODAY.toString())).containsExactlyInAnyOrderElementsOf(all);
        assertThat(searchIds(admin, "createdAtMin", TODAY.plusDays(1).toString())).isEmpty();
        assertThat(searchIds(admin, "createdAtMax", TODAY.toString())).containsExactlyInAnyOrderElementsOf(all);
        assertThat(searchIds(admin, "createdAtMax", TODAY.minusDays(1).toString())).isEmpty();
    }

    @Test
    void search_shouldFilterByUpdateDate_whenUpdatedAtRangeGiven() throws Exception {
        var all = defaultAdminResultIds();

        assertThat(searchIds(admin, "updatedAtMin", TODAY.toString())).containsExactlyInAnyOrderElementsOf(all);
        assertThat(searchIds(admin, "updatedAtMin", TODAY.plusDays(1).toString())).isEmpty();
        assertThat(searchIds(admin, "updatedAtMax", TODAY.toString())).containsExactlyInAnyOrderElementsOf(all);
        assertThat(searchIds(admin, "updatedAtMax", TODAY.minusDays(1).toString())).isEmpty();
    }

    @Test
    void search_shouldSortById_whenSortByIdGiven() throws Exception {
        var expected = sortedDescending(defaultAdminResultIds()).reversed();

        assertSortOrder(admin, "id", expected);
    }

    @Test
    void search_shouldSortByCreationDate_whenSortByCreatedAtGiven() throws Exception {
        var expected = sortedDescending(defaultAdminResultIds()).reversed();

        assertSortOrder(admin, "createdAt", expected);
    }

    @Test
    void search_shouldSortByUpdateDate_whenSortByUpdatedAtGiven() throws Exception {
        var expected = sortedDescending(defaultAdminResultIds()).reversed();

        assertSortOrder(admin, "updatedAt", expected);
    }

    @Test
    void search_shouldUseDefaultSort_whenSortByOrDirectionUnknown() throws Exception {
        var expected = sortedDescending(defaultAdminResultIds());

        assertThat(searchIds(admin, SORT_BY, "unknownField")).containsExactlyElementsOf(expected);
        assertThat(searchIds(admin, SORT_DIRECTION, "SIDEWAYS")).containsExactlyElementsOf(expected);
    }

    @Test
    void search_shouldOrderEqualValuesById_whenSortedByFieldWithEqualValues() throws Exception {
        var sortKey = equalValuesSortKey();
        assumeTrue(sortKey != null);

        assertSortOrder(admin, sortKey, sortedDescending(defaultAdminResultIds()).reversed());
    }

    @Test
    void search_shouldReturnRequestedPage_whenPageAndPageSizeGiven() throws Exception {
        assumeTrue(paged());
        var all = sortedDescending(defaultAdminResultIds());

        var content = search(admin, status().isOk(), "page", "2", "pageSize", "1");

        assertThat(readIds(content)).containsExactly(all.get(1));
        assertThat(JsonPath.<Integer>read(content, "$.currentPage")).isEqualTo(2);
        assertThat(JsonPath.<Integer>read(content, "$.totalPages")).isEqualTo(all.size());
        assertThat(JsonPath.<Number>read(content, "$.totalMatches").longValue()).isEqualTo(all.size());
    }

    @Test
    void search_shouldReturnEmptyPage_whenPageIsAfterLastOne() throws Exception {
        assumeTrue(paged());

        assertThat(searchIds(admin, "page", "100", "pageSize", "1")).isEmpty();
    }

    @Test
    void search_shouldReturnAllRows_whenPageSizeIsZero() throws Exception {
        assumeTrue(paged());
        var all = sortedDescending(defaultAdminResultIds());

        var content = search(admin, status().isOk(), "pageSize", "0");

        assertThat(readIds(content)).containsExactlyElementsOf(all);
        assertThat(JsonPath.<Integer>read(content, "$.currentPage")).isEqualTo(1);
        assertThat(JsonPath.<Number>read(content, "$.totalMatches").longValue()).isEqualTo(all.size());
    }

    @Test
    void search_shouldReturnBadRequest_whenPaginationIsInvalid() throws Exception {
        assumeTrue(paged());

        search(admin, status().isBadRequest(), "page", "0");
        search(admin, status().isBadRequest(), "page", "-1");
        search(admin, status().isBadRequest(), "pageSize", "-1");
        search(admin, status().isBadRequest(), "pageSize", "101");
    }

    @Test
    void search_shouldReturnUnauthorized_whenNotAuthenticated() throws Exception {
        search(null, status().isUnauthorized());
    }

    protected List<Long> readIds(String content) {
        List<Number> ids = JsonPath.read(content, itemsPath() + "[*].id");
        return ids.stream()
                .map(Number::longValue)
                .toList();
    }

    private static List<Long> sortedDescending(List<Long> ids) {
        return ids.stream()
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    private static String joinIds(List<Long> ids) {
        return String.join(",", ids.stream().map(String::valueOf).toList());
    }
}
