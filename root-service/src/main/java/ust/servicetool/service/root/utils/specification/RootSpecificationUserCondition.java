package ust.servicetool.service.root.utils.specification;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.user.User;
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.apache.commons.collections4.SetUtils;

import java.util.Set;
import java.util.function.BiFunction;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RootSpecificationUserCondition<T> {

    private BiFunction<Long, Role, Boolean> predicate;
    private RootSpecificationUserConditionPredicate<T> predicateProducer;

    public Predicate buildPredicate(Long userId, Role userRole,
                                    Root<? extends User> userRoot, Root<T> baseRoot,
                                    AbstractQuery<?> query, CriteriaBuilder builder) {
        if (predicate.apply(userId, userRole)) {
            return predicateProducer.apply(userRoot, baseRoot, query, builder);
        }
        return null;
    }

    public static <T> RootSpecificationUserCondition<T> on(BiFunction<Long, Role, Boolean> predicate,
                                                           RootSpecificationUserConditionPredicate<T> predicateProducer) {
        return new RootSpecificationUserCondition<>(predicate, predicateProducer);
    }

    public static <T> RootSpecificationUserCondition<T> onHasAnyRole(Set<Role> roles,
                                                                     RootSpecificationUserConditionPredicate<T> predicateProducer) {
        return on((userId, userRole) -> SetUtils.emptyIfNull(roles).contains(userRole), predicateProducer);
    }

    public static <T> RootSpecificationUserCondition<T> onHasRole(Role role,
                                                                  RootSpecificationUserConditionPredicate<T> predicateProducer) {
        return on((userId, userRole) -> role.equals(userRole), predicateProducer);
    }

    public static <T> RootSpecificationUserCondition<T> unrestrictedOnRoles(Set<Role> roles) {
        return on((userId, userRole) -> SetUtils.emptyIfNull(roles).contains(userRole),
                (userRoot, baseRoot, query, builder) -> builder.conjunction());
    }

    public static <T> RootSpecificationUserCondition<T> unrestrictedOnRoles(Role... roles) {
        return unrestrictedOnRoles(Set.of(roles));
    }

    public static <T> RootSpecificationUserCondition<T> unrestrictedOnRole(Role role) {
        return on((userId, userRole) -> role.equals(userRole),
                (userRoot, baseRoot, query, builder) -> builder.conjunction());
    }
}
