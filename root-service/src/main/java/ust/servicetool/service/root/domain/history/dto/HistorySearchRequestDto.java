package ust.servicetool.service.root.domain.history.dto;

import ust.servicetool.common.services.domain.search.dto.BaseSearchRequestDto;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class HistorySearchRequestDto extends BaseSearchRequestDto {

    private List<Long> entityIds;
    private List<HistoryEntityType> entityTypes;
    private List<Long> linkedEntityIds;
    private List<HistoryEntityType> linkedEntityTypes;
    private List<Long> createdByUserIds;
    private List<HistoryOperationType> operationTypes;
    private List<HistoryAction> actions;
}
