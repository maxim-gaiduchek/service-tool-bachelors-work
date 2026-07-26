package ust.servicetool.service.root.utils.specification;

import ust.servicetool.common.services.utils.function.QuadFunction;
import ust.servicetool.service.root.domain.user.User;
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@FunctionalInterface
public interface RootSpecificationUserConditionPredicate<T>
        extends QuadFunction<Root<? extends User>, Root<T>, AbstractQuery<?>, CriteriaBuilder, Predicate> {
}
