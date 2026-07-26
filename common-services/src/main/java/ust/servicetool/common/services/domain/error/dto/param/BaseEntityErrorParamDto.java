package ust.servicetool.common.services.domain.error.dto.param;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class BaseEntityErrorParamDto extends ErrorParamDto {

    private Long id;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String entityClass;
}
