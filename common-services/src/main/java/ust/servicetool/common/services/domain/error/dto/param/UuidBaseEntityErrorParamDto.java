package ust.servicetool.common.services.domain.error.dto.param;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UuidBaseEntityErrorParamDto extends ErrorParamDto {

    private UUID id;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String entityClass;
}
