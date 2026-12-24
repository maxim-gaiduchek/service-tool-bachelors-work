package ust.servicetool.common.services.utils.specification;

import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Root;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.services.domain.lang.LanguageCode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.Stream;

public class SortSpecificationBuilder<T> extends AbstractSpecificationBuilder<T> {

    private static final Sort.Direction DEFAULT_SORT_DIRECTION = Sort.Direction.DESC;

    private final List<OrderSpecification<T>> orders = new ArrayList<>();

    protected SortSpecificationBuilder() {
        super();
    }

    protected SortSpecificationBuilder(List<Specification<T>> specifications) {
        super(specifications);
    }

    public static <T> SortSpecificationBuilder<T> orderBy() {
        return new SortSpecificationBuilder<>();
    }

    public static <T> SortSpecificationBuilder<T> orderBy(List<Specification<T>> specifications) {
        return new SortSpecificationBuilder<>(specifications);
    }

    public boolean hasMatchingSortBy(String sortBy) {
        return StringUtils.isNotBlank(sortBy) && orders.stream()
                .anyMatch(order -> order.matches(sortBy));
    }

    public SortSpecificationBuilder<T> on(String sortBy, String fieldName) {
        return on(sortBy, EntityFieldPath.buildJoinAndGet(fieldName));
    }

    public SortSpecificationBuilder<T> on(String sortBy, String firstFieldName, String... fieldNames) {
        return on(sortBy, EntityFieldPath.buildJoinAndGet(firstFieldName, fieldNames));
    }

    public SortSpecificationBuilder<T> on(String sortBy, EntityFieldPath fieldPath) {
        return on(sortBy, List.of(fieldPath));
    }

    public SortSpecificationBuilder<T> on(String sortBy, EntityFieldPath firstFieldPath,
                                          EntityFieldPath... fieldPaths) {
        var concatFieldPaths = Stream.concat(Stream.of(firstFieldPath), Arrays.stream(fieldPaths)).toList();
        return on(sortBy, concatFieldPaths);
    }

    public SortSpecificationBuilder<T> on(String sortBy, List<EntityFieldPath> fieldPaths) {
        return on(sortBy, null, fieldPaths);
    }

    public SortSpecificationBuilder<T> on(String sortBy, Sort.Direction sortDirection,
                                          List<EntityFieldPath> fieldPaths) {
        if (sortBy != null) {
            CollectionUtils.emptyIfNull(fieldPaths).stream()
                    .filter(Objects::nonNull)
                    .forEach(fieldPath -> orders.add(new OrderSpecification<>(sortBy, sortDirection,
                            (root, query, builder) -> buildSortExpression(root, query, builder, fieldPath))));
        }
        return this;
    }

    public SortSpecificationBuilder<T> on(String sortBy,
                                          BiFunction<Root<T>, CriteriaBuilder, Expression<?>> expressionFunction) {
        return on(sortBy, null, expressionFunction);
    }

    public SortSpecificationBuilder<T> on(String sortBy, Sort.Direction sortDirection,
                                          BiFunction<Root<T>, CriteriaBuilder, Expression<?>> expressionFunction) {
        if (sortBy != null && expressionFunction != null) {
            orders.add(new OrderSpecification<>(sortBy, sortDirection,
                    (root, query, builder) -> expressionFunction.apply(root, builder)));
        }
        return this;
    }

    public SortSpecificationBuilder<T> onJsonb(String sortBy, String fieldName) {
        return onJsonb(sortBy, EntityFieldPath.buildJoinAndGet(fieldName));
    }

    public SortSpecificationBuilder<T> onJsonb(String sortBy, String firstFieldName, String... fieldNames) {
        return onJsonb(sortBy, EntityFieldPath.buildJoinAndGet(firstFieldName, fieldNames));
    }

    public SortSpecificationBuilder<T> onJsonb(String sortBy, EntityFieldPath fieldPath) {
        return onJsonb(sortBy, List.of(fieldPath));
    }

    public SortSpecificationBuilder<T> onJsonb(String sortBy, EntityFieldPath firstFieldPath,
                                               EntityFieldPath... fieldPaths) {
        var concatFieldPaths = Stream.concat(Stream.of(firstFieldPath), Arrays.stream(fieldPaths)).toList();
        return onJsonb(sortBy, concatFieldPaths);
    }

    public SortSpecificationBuilder<T> onJsonb(String sortBy, List<EntityFieldPath> fieldPaths) {
        return onJsonb(sortBy, null, fieldPaths);
    }

    public SortSpecificationBuilder<T> onJsonb(String sortBy, Sort.Direction sortDirection,
                                               List<EntityFieldPath> fieldPaths) {
        Arrays.stream(LanguageCode.values())
                .forEach(lang -> CollectionUtils.emptyIfNull(fieldPaths)
                        .forEach(fieldPath -> on(sortBy, sortDirection, (root, builder) -> {
                            var expression = joinAndGet(root, JoinType.LEFT, fieldPath);
                            var valueExpression = jsonbExtractPathText(builder, expression,
                                    builder.literal(lang.name()));
                            return builder.lower(valueExpression);
                        })));
        return this;
    }

    public Specification<T> build(String sortBy, Sort.Direction sortDirection) {
        return (root, query, builder) -> {
            if (query == null) {
                return builder.conjunction();
            }
            var criteriaOrders = orders.stream()
                    .filter(order -> order.matches(sortBy))
                    .map(order -> order.build(root, query, builder, sortDirection))
                    .toList();
            if (!criteriaOrders.isEmpty()) {
                query.orderBy(criteriaOrders);
            }
            return specifications.stream()
                    .map(specification -> specification.toPredicate(root, query, builder))
                    .filter(Objects::nonNull)
                    .reduce(builder.conjunction(), builder::and);
        };
    }

    private record OrderSpecification<T>(
            String sortBy,
            Sort.Direction sortDirection,
            OrderExpression<T> expressionFunction
    ) {

        private OrderSpecification {
            sortDirection = Optional.ofNullable(sortDirection).orElse(DEFAULT_SORT_DIRECTION);
        }

        private boolean matches(String sortBy) {
            return Objects.equals(this.sortBy, sortBy);
        }

        private Order build(Root<T> root, AbstractQuery<?> query, CriteriaBuilder builder,
                            Sort.Direction sortDirection) {
            var expression = expressionFunction.apply(root, query, builder);
            var direction = Optional.ofNullable(sortDirection).orElse(this.sortDirection);
            if (direction.isAscending()) {
                return builder.asc(expression);
            }
            return builder.desc(expression);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Expression<?> buildSortExpression(Root<T> root, AbstractQuery<?> query, CriteriaBuilder builder,
                                              EntityFieldPath fieldPath) {
        var getName = fieldPath.getGetName();
        var joinNames = fieldPath.getJoinNames();
        if (query == null || !crossesCollection(root, getName, joinNames)) {
            return joinAndGet(root, JoinType.LEFT, fieldPath);
        }
        var subquery = query.subquery(Comparable.class);
        var subqueryRoot = subquery.from(root.getJavaType());
        Expression<Comparable> path = collectionPath(root, subqueryRoot, getName, joinNames);
        return subquery.select(builder.least(path))
                .where(builder.equal(subqueryRoot.get(ID_FIELD_NAME), root.get(ID_FIELD_NAME)));
    }

    @FunctionalInterface
    private interface OrderExpression<T> {

        Expression<?> apply(Root<T> root, AbstractQuery<?> query, CriteriaBuilder builder);
    }
}
