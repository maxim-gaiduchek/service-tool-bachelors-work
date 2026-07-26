package ust.servicetool.common.services.domain.error.mapper;

import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;

import java.util.List;

public interface ErrorDeveloperDescriptionMapper {

    String getDeveloperDescription(String description, List<ErrorParamDto> errorParamDtos);
}
