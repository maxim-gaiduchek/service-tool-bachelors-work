package ust.servicetool.common.services.domain.error.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorDto {

    private String statusCode;
    private String code;
    private String description;
    private String developerDescription;
    private ZonedDateTime timestamp;
    private List<ErrorParamDto> params;
    private Map<String, List<String>> errors;
}
