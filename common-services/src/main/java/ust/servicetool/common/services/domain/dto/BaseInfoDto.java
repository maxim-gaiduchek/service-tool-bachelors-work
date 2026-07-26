package ust.servicetool.common.services.domain.dto;

import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import jakarta.validation.constraints.NotNull;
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
public class BaseInfoDto {

    @NotNull(message = "Id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    private String name;
}
