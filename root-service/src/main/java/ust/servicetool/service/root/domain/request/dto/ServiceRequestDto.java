package ust.servicetool.service.root.domain.request.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.ConvertGroup;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeDto;
import ust.servicetool.service.root.domain.request.validation.group.ServiceRequestCreateEmergencyGroup;
import ust.servicetool.service.root.domain.request.validation.group.ServiceRequestUpdateStatusGroup;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonDto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ServiceRequestDto {

    @NotNull(message = "Service request's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;

    private String issueDescription;
    private LocalDate preferredExecutionDate;
    private LocalTime preferredExecutionTime;
    private String resultComment;

    @NotNull(message = "Service request's type must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private ServiceRequestTypeDto requestType;
    @NotNull(message = "Service request's status must not be null", groups = {ServiceRequestUpdateStatusGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = ServiceRequestUpdateStatusGroup.class, to = IdRequiredGroup.class)
    @Valid
    private ServiceRequestStatusDto requestStatus;

    @NotEmpty(message = "Service request's units must not be empty",
            groups = {CreateGroup.class, UpdateGroup.class, ServiceRequestCreateEmergencyGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private List<UnitBaseInfoDto> units;
    private ContactPersonDto createdByContactPerson;

    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;
}
