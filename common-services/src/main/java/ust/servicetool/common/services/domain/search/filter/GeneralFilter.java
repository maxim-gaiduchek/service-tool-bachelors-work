package ust.servicetool.common.services.domain.search.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.DateTimeUtils;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(builderMethodName = "generalFilterBuilder")
@Getter
@Setter
@ToString
public class GeneralFilter<T extends BaseEntity> extends GeneralPagination<T> {

    protected List<Long> ids;
    protected LocalDate createdAtMin;
    protected LocalDate createdAtMax;
    protected LocalDate updatedAtMin;
    protected LocalDate updatedAtMax;

    {
        sortSpecification
                .on("id", BaseEntity.Fields.id)
                .on("createdAt", BaseEntity.Fields.createdAt)
                .on("updatedAt", BaseEntity.Fields.updatedAt);
    }

    public Specification<T> buildSpecification() {
        var builder = SpecificationBuilder.<T>where();

        builder.in(BaseEntity.Fields.id, ids);

        if (createdAtMin != null) {
            var startDay = DateTimeUtils.convertDateStartDay(createdAtMin);
            builder.gte(BaseEntity.Fields.createdAt, startDay);
        }

        if (createdAtMax != null) {
            var endDay = DateTimeUtils.convertDateEndDay(createdAtMax);
            builder.lte(BaseEntity.Fields.createdAt, endDay);
        }

        if (updatedAtMin != null) {
            var startDay = DateTimeUtils.convertDateStartDay(updatedAtMin);
            builder.gte(BaseEntity.Fields.updatedAt, startDay);
        }

        if (updatedAtMax != null) {
            var endDay = DateTimeUtils.convertDateEndDay(updatedAtMax);
            builder.lte(BaseEntity.Fields.updatedAt, endDay);
        }

        return builder.build();
    }

    public Specification<T> buildSpecificationWithSort() {
        return buildSpecification()
                .and(buildSortSpecification())
                .and(buildIdOrderSpecification());
    }

    protected Specification<T> buildIdOrderSpecification() {
        var direction = getSortDirection();
        return (root, query, builder) -> {
            if (query != null) {
                var orders = new ArrayList<>(query.getOrderList());
                var idPath = root.get(BaseEntity.Fields.id);
                orders.add(direction.isAscending() ? builder.asc(idPath) : builder.desc(idPath));
                query.orderBy(orders);
            }
            return builder.conjunction();
        };
    }
}
