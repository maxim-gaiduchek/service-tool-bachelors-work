package ust.servicetool.service.root.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;

@AllArgsConstructor
@SuperBuilder(builderMethodName = "generalSecurityFilterBuilder")
@Getter
@Setter
@ToString
public abstract class GeneralSecurityFilter<T extends BaseEntity> extends GeneralFilter<T> {

    public abstract Specification<T> buildSpecification(Long userId, Role userRole);

    public Specification<T> buildSpecificationWithSort(Long userId, Role userRole) {
        return buildSpecification(userId, userRole)
                .and(buildSortSpecification())
                .and(buildIdOrderSpecification());
    }
}
