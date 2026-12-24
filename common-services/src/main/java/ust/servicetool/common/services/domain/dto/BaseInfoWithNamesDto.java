package ust.servicetool.common.services.domain.dto;

import ust.servicetool.common.services.domain.lang.LanguageCode;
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
public class BaseInfoWithNamesDto {

    private Long id;
    private Map<LanguageCode, String> names;
    private Boolean deleted;
}
