package ust.servicetool.common.services.domain.error.dto.param;

import ust.servicetool.common.services.domain.error.ErrorParamEntityType;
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
public class ErrorParamDto {

    private Integer index;
    private ErrorParamEntityType entityType;
}
