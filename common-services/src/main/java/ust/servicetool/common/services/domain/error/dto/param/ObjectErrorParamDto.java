package ust.servicetool.common.services.domain.error.dto.param;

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
public class ObjectErrorParamDto extends ErrorParamDto {

    private String entityClass;
    private String value;
}
