package ust.servicetool.common.services.amqp.domain.notification.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.domain.lang.LanguageCode;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class SendNewServiceRequestEmailRequestDto extends EmailRequestDto {

    @NotNull(message = "New service request email request's service request id must not be null")
    private Long serviceRequestId;
    @NotNull(message = "New service request email request's emergency flag must not be null")
    private Boolean emergency;
    @NotEmpty(message = "New service request email request's request type names must not be empty")
    private Map<LanguageCode, String> requestTypeNames;
    private String companyName;
    @NotEmpty(message = "New service request email request's units must not be empty")
    @Valid
    private List<ServiceRequestUnitEmailDto> units;
    private LocalDate preferredExecutionDate;
    private LocalTime preferredExecutionTime;
}
