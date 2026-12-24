package ust.servicetool.service.root.domain.history.filter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.Specification;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.EntityFieldPath;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import ust.servicetool.service.root.domain.user.User;

import java.util.List;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class HistoryFilter extends GeneralFilter<History> {

    private List<Long> entityIds;
    private List<HistoryEntityType> entityTypes;
    private List<Long> linkedEntityIds;
    private List<HistoryEntityType> linkedEntityTypes;
    private List<Long> createdByUserIds;
    private List<HistoryOperationType> operationTypes;
    private List<HistoryAction> actions;

    {
        sortSpecification
                .on("createdBy", List.of(
                        EntityFieldPath.buildJoinAndGet(History.Fields.createdByUser, User.Fields.lastName),
                        EntityFieldPath.buildJoinAndGet(History.Fields.createdByUser, User.Fields.firstName),
                        EntityFieldPath.buildJoinAndGet(History.Fields.createdByUser, User.Fields.middleName)
                ))
                .on("operationType", History.Fields.operationType)
                .on("action", History.Fields.action);
    }

    @Override
    public Specification<History> buildSpecification() {
        var generalSpecification = super.buildSpecification();
        return SpecificationBuilder.<History>where()
                .in(History.Fields.entityId, entityIds)
                .in(History.Fields.entityType, entityTypes)
                .in(History.Fields.linkedEntityId, linkedEntityIds)
                .in(History.Fields.linkedEntityType, linkedEntityTypes)
                .in(BaseEntity.Fields.id, createdByUserIds, History.Fields.createdByUser)
                .in(History.Fields.operationType, operationTypes)
                .in(History.Fields.action, actions)
                .build()
                .and(generalSpecification);
    }

    public Specification<History> buildSpecificationWithSort(Role userRole) {
        return buildSpecificationWithSort()
                .and(buildVisibilitySpecification(userRole));
    }

    private Specification<History> buildVisibilitySpecification(Role userRole) {
        return (root, query, builder) -> {
            var notRestricted = builder.isFalse(root.get(History.Fields.restricted));
            if (userRole == null) {
                return notRestricted;
            }
            var visibleRoles = root.<Set<Role>>get(History.Fields.visibleRoles);
            return builder.or(notRestricted, builder.isMember(userRole, visibleRoles));
        };
    }
}
