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
// in case if it is tried to fetch name in ErrorParamMapper.mapBaseEntityToParamDto() using reflection and name is null
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NamedUuidBaseEntityErrorParamDto extends UuidBaseEntityErrorParamDto {

    private String name;
    private Boolean deleted;
}
