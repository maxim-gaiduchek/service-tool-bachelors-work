package ust.servicetool.common.services.domain.search.filter;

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
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.specification.SortSpecificationBuilder;
import ust.servicetool.common.services.domain.error.ErrorParamEntityType;
import ust.servicetool.common.services.domain.error.dto.param.ObjectErrorParamDto;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.exception.code.ValidationExceptionCode;

import java.util.Optional;

@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(builderMethodName = "generalPaginationBuilder")
@Getter
@Setter
@ToString
public class GeneralPagination<T> {

    protected static final String DEFAULT_SORT_BY = BaseEntity.Fields.createdAt;
    protected static final Sort.Direction DEFAULT_SORT_DIRECTION = Sort.Direction.DESC;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_UNPAGED_SIZE = 1000;
    private static final String PAGE_PARAMETER = "page";
    private static final String PAGE_SIZE_PARAMETER = "pageSize";

    protected final SortSpecificationBuilder<T> sortSpecification = SortSpecificationBuilder.orderBy();

    @Builder.Default
    protected Integer page = 1;
    @Builder.Default
    protected Integer pageSize = 20;
    protected String sortBy;
    protected String sortDirection;

    public Pageable buildPageable() {
        checkInRange(PAGE_PARAMETER, page, 1, Integer.MAX_VALUE);
        checkInRange(PAGE_SIZE_PARAMETER, pageSize, 0, MAX_PAGE_SIZE);
        if (pageSize == 0) {
            return PageRequest.of(0, MAX_UNPAGED_SIZE);
        }
        return PageRequest.of(page - 1, pageSize);
    }

    private static void checkInRange(String parameterName, Integer value, int minValue, int maxValue) {
        if (value == null || value < minValue || value > maxValue) {
            throw new ValidationException(ValidationExceptionCode.INVALID_PARAMETER, ObjectErrorParamDto.builder()
                    .index(0)
                    .entityType(ErrorParamEntityType.VALUE)
                    .value(parameterName)
                    .build());
        }
    }

    public Specification<T> buildSortSpecification() {
        return sortSpecification.build(getSortBy(), getSortDirection());
    }

    public String getSortBy() {
        return Optional.ofNullable(sortBy)
                .filter(sortSpecification::hasMatchingSortBy)
                .orElse(getDefaultSortBy());
    }

    protected Sort.Direction getSortDirection() {
        return Sort.Direction.fromOptionalString(sortDirection)
                .orElse(getDefaultSortDirection());
    }

    protected String getDefaultSortBy() {
        return DEFAULT_SORT_BY;
    }

    protected Sort.Direction getDefaultSortDirection() {
        return DEFAULT_SORT_DIRECTION;
    }
}
