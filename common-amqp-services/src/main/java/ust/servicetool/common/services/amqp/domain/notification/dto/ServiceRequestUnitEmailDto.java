package ust.servicetool.common.services.amqp.domain.notification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ServiceRequestUnitEmailDto {

    @NotBlank(message = "Service request unit email's unit type must not be empty")
    private String unitType;
    @NotBlank(message = "Service request unit email's serial number must not be empty")
    private String serialNumber;
    private String model;
    private String locationName;
}
