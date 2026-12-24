package ust.servicetool.service.root.domain.request.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.domain.dto.BaseInfoDto;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;

import java.time.LocalDate;
import java.time.LocalTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ServiceRequestHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private String issueDescription;
    private LocalDate preferredExecutionDate;
    private LocalTime preferredExecutionTime;
    private String resultComment;
    private BaseInfoDto requestType;
    private BaseInfoDto requestStatus;
}
