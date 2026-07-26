package ust.servicetool.service.root.domain.general.dto;

import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.validation.annotation.LanguageRequired;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.validation.group.ServiceRequestDefaultGroup;
import ust.servicetool.service.root.domain.general.validation.group.ServiceRequestEmergencyGroup;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ServiceRequestStatusDto {

    @NotNull(message = "Service request status's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @LanguageRequired(value = LanguageCode.EN, message = "Service request status's name must be at least in English version",
            groups = {CreateGroup.class, UpdateGroup.class})
    private Map<LanguageCode, String> names;
    @NotNull(message = "Service request status's status group must not be null", groups = {CreateGroup.class})
    private ServiceRequestStatusGroup statusGroup;
    private Map<LanguageCode, String> descriptions;
    private Boolean deleted;
    @Builder.Default
    @AssertTrue(message = "Service request status's default flag cannot be set up to false", groups = {ServiceRequestDefaultGroup.class})
    private Boolean defaultFlag = false;
    @Builder.Default
    @AssertTrue(message = "Service request status's emergency flag cannot be set up to false", groups = {ServiceRequestEmergencyGroup.class})
    private Boolean emergencyFlag = false;
}
