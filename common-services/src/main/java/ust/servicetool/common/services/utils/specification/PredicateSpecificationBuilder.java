package ust.servicetool.common.services.utils.specification;

import jakarta.persistence.criteria.Expression;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;

public abstract class PredicateSpecificationBuilder<T, R extends PredicateSpecificationBuilder<T, R>> extends AbstractSpecificationBuilder<T> {

    private static final char LIKE_ESCAPE_CHAR = '!';

    public R eq(String fieldName, Object value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                var join = joinAndGet(root, fieldName, joinNames);
                return criteriaBuilder.equal(join, value);
            });
        }
        return self();
    }

    public <D extends Comparable<? super D>> R gt(String fieldName, D value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                Expression<D> join = joinAndGet(root, fieldName, joinNames);
                return criteriaBuilder.greaterThan(join, value);
            });
        }
        return self();
    }

    public <D extends Comparable<? super D>> R gte(String fieldName, D value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                Expression<D> join = joinAndGet(root, fieldName, joinNames);
                return criteriaBuilder.greaterThanOrEqualTo(join, value);
            });
        }
        return self();
    }

    public <D extends Comparable<? super D>> R lt(String fieldName, D value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                Expression<D> join = joinAndGet(root, fieldName, joinNames);
                return criteriaBuilder.lessThan(join, value);
            });
        }
        return self();
    }

    public <D extends Comparable<? super D>> R lte(String fieldName, D value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                Expression<D> join = joinAndGet(root, fieldName, joinNames);
                return criteriaBuilder.lessThanOrEqualTo(join, value);
            });
        }
        return self();
    }

    public R in(String fieldName, Collection<?> inCollection, String... joinNames) {
        if (CollectionUtils.isNotEmpty(inCollection)) {
            specifications.add((root, query, criteriaBuilder) -> {
                if (query != null && crossesCollection(root, fieldName, joinNames)) {
                    return criteriaBuilder.exists(correlatedSubquery(root, query, criteriaBuilder,
                            (subqueryRoot, subquery) -> collectionPath(root, subqueryRoot, fieldName, joinNames)
                                    .in(inCollection)));
                }
                var join = joinAndGet(root, fieldName, joinNames);
                return join.in(inCollection);
            });
        }
        return self();
    }

    public R collectionIn(String collectionFieldName, Collection<?> inCollection) {
        if (CollectionUtils.isNotEmpty(inCollection)) {
            specifications.add((root, query, criteriaBuilder) -> {
                if (query != null) {
                    return criteriaBuilder.exists(correlatedSubquery(root, query, criteriaBuilder,
                            (subqueryRoot, subquery) -> subqueryRoot.join(collectionFieldName).in(inCollection)));
                }
                var join = join(root, collectionFieldName);
                if (join != null) {
                    return join.in(inCollection);
                }
                return criteriaBuilder.conjunction();
            });
        }
        return self();
    }

    public R likeIgnoreCase(String fieldName, String likeStr, String... joinNames) {
        if (StringUtils.isNotBlank(likeStr)) {
            specifications.add((root, query, criteriaBuilder) -> {
                var pattern = "%%%s%%".formatted(escapeLikePattern(likeStr.toLowerCase()));
                Expression<String> join = joinAndGet(root, fieldName, joinNames);
                return criteriaBuilder.like(criteriaBuilder.lower(join), pattern, LIKE_ESCAPE_CHAR);
            });
        }
        return self();
    }

    public SortSpecificationBuilder<T> orderBy() {
        return new SortSpecificationBuilder<>(specifications);
    }

    protected abstract R self();

    private static String escapeLikePattern(String value) {
        return value.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}
