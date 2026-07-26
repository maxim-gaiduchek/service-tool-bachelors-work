package ust.servicetool.common.services.domain.search.filter;

import ust.servicetool.common.services.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(builderMethodName = "generalPaginationBuilder")
@Getter
@Setter
@ToString
public class GeneralPagination {

    @Builder.Default
    protected Integer page = 1;
    @Builder.Default
    protected Integer pageSize = 20;
    protected String sortBy;
    protected String sortDirection;

    protected final Map<String, List<String>> sortVariants = new HashMap<>();
    protected static final String DEFAULT_SORT_BY = BaseEntity.Fields.createdAt;
    protected static final Sort.Direction DEFAULT_SORT_DIRECTION = Sort.Direction.DESC;

    public Pageable buildPageable() {
        if (pageSize == 0) {
            return PageRequest.of(0, Integer.MAX_VALUE, buildSort());
        }
        return PageRequest.of(page - 1, pageSize, buildSort());
    }

    protected Sort buildSort() {
        var direction = getSortDirection();
        var properties = sortVariants.getOrDefault(sortBy, List.of(getDefaultSortBy()));
        return Sort.by(direction, properties.toArray(String[]::new));
    }

    protected Sort.Direction getSortDirection() {
        return Sort.Direction.fromOptionalString(sortDirection)
                .orElse(DEFAULT_SORT_DIRECTION);
    }

    protected String getDefaultSortBy() {
        return DEFAULT_SORT_BY;
    }
}
