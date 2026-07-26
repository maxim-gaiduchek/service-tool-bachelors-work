package ust.servicetool.service.root.domain.user.filter;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class WorkerFilter extends UserFilter<Worker> {

    private List<Long> regionIds;
    private List<Role> roles;

    {
        sortVariants.put("region", List.of("region.name"));
        sortVariants.put("role", List.of(User.Fields.roles));
    }

    @Override
    public Specification<Worker> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<Worker>where()
                .in(BaseEntity.Fields.id, regionIds, Worker.Fields.regions)
                .collectionIn(User.Fields.roles, roles)
                .build()
                .and(generalSpecification);
    }
}
