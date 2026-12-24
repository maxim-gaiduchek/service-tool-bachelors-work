package ust.servicetool.service.root.domain.request.dto;

import ust.servicetool.common.services.domain.search.dto.BaseSearchRequestDto;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ServiceRequestSearchRequestDto extends BaseSearchRequestDto {

    private LocalDate preferredExecutionDateMin;
    private LocalDate preferredExecutionDateMax;
    private LocalTime preferredExecutionTimeMin;
    private LocalTime preferredExecutionTimeMax;
    private List<Long> requestTypeIds;
    private List<Long> requestStatusIds;
    private List<ServiceRequestStatusGroup> requestStatusGroups;
    private List<Long> unitIds;
    private List<Long> locationIds;
    private List<Long> regionIds;
    private List<Long> companyIds;
    private List<Long> createdByContactPersonIds;
}
