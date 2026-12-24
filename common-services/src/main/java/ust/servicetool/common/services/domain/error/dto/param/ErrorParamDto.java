package ust.servicetool.common.services.domain.error.dto.param;

import com.fasterxml.jackson.annotation.JsonInclude;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorParamDto {

    private Integer index;
    private ErrorParamEntityType entityType;
    private String entityClass;
}
