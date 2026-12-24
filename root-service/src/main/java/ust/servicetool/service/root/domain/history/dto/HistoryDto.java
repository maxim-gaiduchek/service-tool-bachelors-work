package ust.servicetool.service.root.domain.history.dto;

import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryChangeItem;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import ust.servicetool.service.root.domain.user.dto.UserBaseInfoDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.ZonedDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class HistoryDto {

    private Long id;
    private Long entityId;
    private HistoryEntityType entityType;
    private Long linkedEntityId;
    private HistoryEntityType linkedEntityType;
    private String linkedContractNumber;
    private HistoryOperationType operationType;
    private HistoryAction action;
    private UserBaseInfoDto createdByUser;
    private List<HistoryChangeItem> changes;
    private ZonedDateTime createdAt;
}
