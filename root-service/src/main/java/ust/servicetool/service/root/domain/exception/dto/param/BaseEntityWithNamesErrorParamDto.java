package ust.servicetool.service.root.domain.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class BaseEntityWithNamesErrorParamDto extends BaseEntityErrorParamDto {

    private Map<LanguageCode, String> names;
    private Boolean deleted;
}
