package ust.servicetool.common.services.utils.specification;

import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.ManagedType;
import jakarta.persistence.metamodel.PluralAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.Stream;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AbstractSpecificationBuilder<T> {

    protected static final String JSONB_EXTRACT_PATH_TEXT_FUNCTION_NAME = "jsonb_extract_path_text";
    protected static final String ID_FIELD_NAME = "id";

    protected final List<Specification<T>> specifications = new ArrayList<>();

    protected AbstractSpecificationBuilder(List<Specification<T>> specifications) {
        if (specifications != null) {
            this.specifications.addAll(specifications);
        }
    }

    public Specification<T> build() {
        return (root, query, builder) -> specifications.stream()
                .map(specification -> specification.toPredicate(root, query, builder))
                .filter(Objects::nonNull)
                .reduce(builder.conjunction(), builder::and);
    }

    protected <D> Expression<D> function(CriteriaBuilder builder, String name, Class<D> type, Expression<?>... args) {
        return builder.function(name, type, args);
    }

    protected Expression<String> jsonbExtractPathText(CriteriaBuilder builder, Expression<?> value,
                                                      Expression<?> fieldName) {
        return function(builder, JSONB_EXTRACT_PATH_TEXT_FUNCTION_NAME, String.class, value, fieldName);
    }

    protected <D> Expression<D> joinAndGet(Root<T> root, EntityFieldPath fieldPath) {
        return joinAndGet(root, fieldPath.getGetName(), fieldPath.getJoinNames());
    }

    protected <D> Expression<D> joinAndGet(Root<T> root, JoinType joinType, EntityFieldPath fieldPath) {
        return joinAndGet(root, joinType, fieldPath.getGetName(), fieldPath.getJoinNames());
    }

    protected <D> Expression<D> joinAndGet(Root<T> root, String getName, String... joinNames) {
        if (ArrayUtils.isEmpty(joinNames)) {
            return root.get(getName);
        }
        return Arrays.stream(joinNames)
                .skip(1)
                .reduce(root.join(joinNames[0]), From::join, (a, b) -> b)
                .get(getName);
    }

    protected <D> Expression<D> joinAndGet(Root<T> root, JoinType joinType, String getName, String... joinNames) {
        if (ArrayUtils.isEmpty(joinNames)) {
            return root.get(getName);
        }
        return Arrays.stream(joinNames)
                .skip(1)
                .reduce(
                        root.join(joinNames[0], joinType),
                        (joinedObj, fieldName) -> joinedObj.join(fieldName, joinType),
                        (a, b) -> b
                )
                .get(getName);
    }

    protected <D> Expression<D> join(Root<T> root, EntityFieldPath fieldPath) {
        return join(root, fieldPath.getJoinNames());
    }

    protected <D> Expression<D> join(Root<T> root, String... joinNames) {
        if (ArrayUtils.isEmpty(joinNames)) {
            return null;
        }
        return Arrays.stream(joinNames)
                .skip(1)
                .reduce(root.join(joinNames[0]), From::join, (a, b) -> b);
    }

    protected boolean crossesCollection(Root<T> root, String getName, String... joinNames) {
        return findPathAttributes(root, getName, joinNames).stream().anyMatch(Attribute::isCollection);
    }

    protected Subquery<Long> correlatedSubquery(Root<T> root, AbstractQuery<?> query, CriteriaBuilder builder,
                                                BiFunction<Root<? extends T>, Subquery<Long>, Predicate> condition) {
        var subquery = query.subquery(Long.class);
        var subqueryRoot = subquery.from(root.getJavaType());
        return subquery.select(subqueryRoot.get(ID_FIELD_NAME))
                .where(builder.and(
                        builder.equal(subqueryRoot.get(ID_FIELD_NAME), root.get(ID_FIELD_NAME)),
                        condition.apply(subqueryRoot, subquery)
                ));
    }

    @SuppressWarnings("unchecked")
    protected <D> Expression<D> collectionPath(Root<T> root, From<?, ?> from, String getName, String... joinNames) {
        var attributes = findPathAttributes(root, getName, joinNames);
        From<?, ?> current = from;
        for (var joinName : ArrayUtils.nullToEmpty(joinNames)) {
            current = current.join(joinName);
        }
        var lastIsCollection = !attributes.isEmpty() && attributes.getLast().isCollection();
        return lastIsCollection ? (Expression<D>) current.join(getName) : current.get(getName);
    }

    private List<Attribute<?, ?>> findPathAttributes(Root<T> root, String getName, String... joinNames) {
        var names = Stream.concat(Arrays.stream(ArrayUtils.nullToEmpty(joinNames)), Stream.ofNullable(getName))
                .toList();
        var attributes = new ArrayList<Attribute<?, ?>>();
        ManagedType<?> type = root.getModel();
        for (var name : names) {
            if (type == null) {
                break;
            }
            Attribute<?, ?> attribute = type.getAttribute(name);
            attributes.add(attribute);
            type = fetchManagedType(attribute).orElse(null);
        }
        return attributes;
    }

    private static Optional<ManagedType<?>> fetchManagedType(Attribute<?, ?> attribute) {
        if (attribute instanceof PluralAttribute<?, ?, ?> pluralAttribute
            && pluralAttribute.getElementType() instanceof ManagedType<?> managedType) {
            return Optional.of(managedType);
        }
        if (attribute instanceof SingularAttribute<?, ?> singularAttribute
            && singularAttribute.getType() instanceof ManagedType<?> managedType) {
            return Optional.of(managedType);
        }
        return Optional.empty();
    }
}
