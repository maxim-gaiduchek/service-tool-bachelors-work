package ust.servicetool.common.services.utils.specification;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class AbstractSpecificationBuilder<T, R extends AbstractSpecificationBuilder<T, R>> {

    protected final List<Specification<T>> specifications = new ArrayList<>();

    protected abstract R self();

    public R eq(String fieldName, Object value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                var join = joinManyAndGet(root, fieldName, joinNames);
                return criteriaBuilder.equal(join, value);
            });
        }
        return self();
    }

    public <D extends Comparable<? super D>> R gt(String fieldName, D value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                Expression<D> join = joinManyAndGet(root, fieldName, joinNames);
                return criteriaBuilder.greaterThan(join, value);
            });
        }
        return self();
    }

    public <D extends Comparable<? super D>> R gte(String fieldName, D value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                Expression<D> join = joinManyAndGet(root, fieldName, joinNames);
                return criteriaBuilder.greaterThanOrEqualTo(join, value);
            });
        }
        return self();
    }

    public <D extends Comparable<? super D>> R lt(String fieldName, D value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                Expression<D> join = joinManyAndGet(root, fieldName, joinNames);
                return criteriaBuilder.lessThan(join, value);
            });
        }
        return self();
    }

    public <D extends Comparable<? super D>> R lte(String fieldName, D value, String... joinNames) {
        if (value != null) {
            specifications.add((root, query, criteriaBuilder) -> {
                Expression<D> join = joinManyAndGet(root, fieldName, joinNames);
                return criteriaBuilder.lessThanOrEqualTo(join, value);
            });
        }
        return self();
    }

    public R in(String fieldName, Collection<?> inCollection, String... joinNames) {
        if (CollectionUtils.isNotEmpty(inCollection)) {
            specifications.add((root, query, criteriaBuilder) -> {
                var join = joinManyAndGet(root, fieldName, joinNames);
                return join.in(inCollection);
            });
        }
        return self();
    }

    public R collectionIn(String collectionFieldName, Collection<?> inCollection) {
        if (CollectionUtils.isNotEmpty(inCollection)) {
            specifications.add((root, query, criteriaBuilder) -> {
                var join = joinMany(root, collectionFieldName);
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
                var pattern = "%%%s%%".formatted(likeStr.toLowerCase());
                Expression<String> join = joinManyAndGet(root, fieldName, joinNames);
                return criteriaBuilder.like(criteriaBuilder.lower(join), pattern);
            });
        }
        return self();
    }

    public Specification<T> build() {
        return specifications.stream()
                .reduce(Specification::and)
                .orElse(Specification.unrestricted());
    }

    protected <D> Expression<D> joinManyAndGet(Root<T> root, String getName, String... joinNames) {
        if (ArrayUtils.isEmpty(joinNames)) {
            return root.get(getName);
        }
        return Arrays.stream(joinNames)
                .skip(1)
                .reduce(root.join(joinNames[0]), From::join, (a, b) -> b)
                .get(getName);
    }

    protected <D> Expression<D> joinMany(Root<T> root, String... joinNames) {
        if (ArrayUtils.isEmpty(joinNames)) {
            return null;
        }
        return Arrays.stream(joinNames)
                .skip(1)
                .reduce(root.join(joinNames[0]), From::join, (a, b) -> b);
    }
}
