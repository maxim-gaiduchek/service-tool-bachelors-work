package ust.servicetool.service.root.domain.history.filter;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.search.filter.GeneralFilter;
import ust.servicetool.common.services.utils.specification.SpecificationBuilder;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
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
public class HistoryFilter extends GeneralFilter<History> {

    private List<Long> entityIds;
    private List<HistoryEntityType> entityTypes;
    private List<Long> linkedEntityIds;
    private List<HistoryEntityType> linkedEntityTypes;
    private List<Long> createdByUserIds;
    private List<HistoryOperationType> operationTypes;
    private List<HistoryAction> actions;

    {
        sortVariants.put("createdBy", List.of("createdByUser.lastName", "createdByUser.firstName",
                "createdByUser.middleName"));
        sortVariants.put("operationType", List.of(History.Fields.operationType));
        sortVariants.put("action", List.of(History.Fields.action));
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
}
