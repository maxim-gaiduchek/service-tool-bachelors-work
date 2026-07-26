package ust.servicetool.common.services.domain.error.mapper;

import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Profile("!local & !local_to_dev & !dev")
public class ProdErrorDeveloperDescriptionMapperImpl implements ErrorDeveloperDescriptionMapper {

    @Override
    public String getDeveloperDescription(String description, List<ErrorParamDto> errorParamDtos) {
        return null;
    }
}
