package ust.servicetool.service.root.utils.specification;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.contract.Contract;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.experimental.UtilityClass;

import java.time.LocalDate;

@UtilityClass
public class RootSpecificationBuilderHelper {

    public Predicate buildExistActiveContractSubqueryPredicate(Subquery<?> contractQuery, Root<Contract> contractRoot,
                                                               CriteriaBuilder builder, Predicate contractPredicate) {
        return builder.exists(
                contractQuery.select(contractRoot.get(BaseEntity.Fields.id))
                        .where(builder.and(
                                contractPredicate,
                                buildActiveContractPredicate(contractRoot, builder)
                        ))
        );
    }

    public Predicate buildActiveContractPredicate(Root<Contract> contractRoot, CriteriaBuilder builder) {
        var now = LocalDate.now();
        return builder.and(
                builder.lessThanOrEqualTo(contractRoot.get(Contract.Fields.contractStartDate), now),
                builder.or(
                        contractRoot.get(Contract.Fields.contractEndDate).isNull(),
                        builder.greaterThanOrEqualTo(contractRoot.get(Contract.Fields.contractEndDate), now)
                )
        );
    }
}
