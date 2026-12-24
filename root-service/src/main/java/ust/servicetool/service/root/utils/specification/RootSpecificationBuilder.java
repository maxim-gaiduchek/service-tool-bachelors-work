package ust.servicetool.service.root.utils.specification;

import jakarta.persistence.criteria.Root;
import org.apache.commons.collections4.CollectionUtils;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.specification.PredicateSpecificationBuilder;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;

import java.util.List;
import java.util.Objects;

public class RootSpecificationBuilder<T> extends PredicateSpecificationBuilder<T, RootSpecificationBuilder<T>> {

    public static <T> RootSpecificationBuilder<T> where() {
        return new RootSpecificationBuilder<>();
    }

    public RootSpecificationBuilder<T> applyUserFilters(Long userId, Role userRole,
                                                        List<RootSpecificationUserCondition<T>> conditions) {
        if (userId == null || userRole == null || CollectionUtils.isEmpty(conditions)) {
            specifications.add((root, query, builder) -> builder.disjunction());
            return self();
        }
        specifications.add((root, query, builder) -> {
            if (query == null) {
                return builder.disjunction();
            }
            var subquery = query.subquery(Long.class);
            Root<? extends User> userRoot;
            if (Role.WORKER_ROLES.contains(userRole)) {
                userRoot = subquery.from(Worker.class);
            } else if (Role.ROLE_COMPANY_CONTACT_PERSON.equals(userRole)) {
                userRoot = subquery.from(ContactPerson.class);
            } else {
                return builder.disjunction();
            }
            var conditionsPredicatesList = CollectionUtils.emptyIfNull(conditions).stream()
                    .map(condition -> condition.buildPredicate(userId, userRole, userRoot, root, subquery, builder))
                    .filter(Objects::nonNull)
                    .toList();
            if (conditionsPredicatesList.isEmpty()) {
                return builder.disjunction();
            }
            var userPredicate = builder.equal(userRoot.get(BaseEntity.Fields.id), userId);
            var conditionsPredicate = conditionsPredicatesList.stream()
                    .reduce(builder.conjunction(), builder::and);
            subquery.select(userRoot.get(BaseEntity.Fields.id))
                    .where(builder.and(userPredicate, conditionsPredicate));
            return builder.exists(subquery);
        });
        return self();
    }

    @Override
    protected RootSpecificationBuilder<T> self() {
        return this;
    }
}
