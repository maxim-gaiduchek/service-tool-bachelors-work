package ust.servicetool.common.services.amqp.domain.notification.dto;

import ust.servicetool.common.services.domain.dto.BaseInfoDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class SendNewServiceRequestEmailRequestDto extends EmailRequestDto {

    @NotNull(message = "New service request email request's service request id must not be null")
    private Long serviceRequestId;
    @NotNull(message = "New service request email request's contact person must not be null")
    @Valid
    private UserBaseInfoCommonDto contactPerson;
    @NotNull(message = "New service request email request's company must not be null")
    @Valid
    private BaseInfoDto company;
}
