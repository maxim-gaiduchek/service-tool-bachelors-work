package ust.servicetool.common.services.domain.error.mapper;

import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.domain.error.dto.param.ObjectErrorParamDto;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

@Service
@Profile("local | local_to_dev | dev")
public class DevErrorDeveloperDescriptionMapper implements ErrorDeveloperDescriptionMapper {

    private static final String DELIMITER = "\\{}";
    private static final String WITH_ID = "with id ";

    @Override
    public String getDeveloperDescription(String description, List<ErrorParamDto> errorParamDtos) {
        if (description == null || CollectionUtils.isEmpty(errorParamDtos)) {
            return description;
        }
        var parsableDescription = StringUtils.SPACE + description + StringUtils.SPACE;
        var parts = parsableDescription.split(DELIMITER);
        if (parts.length <= 1) {
            return description;
        }
        var params = errorParamDtos.stream()
                .sorted(Comparator.comparingInt(ErrorParamDto::getIndex))
                .toList();
        var sb = new StringBuilder(parts[0]);
        IntStream.range(1, parts.length)
                .forEach(i -> sb.append(getReplacement(params, i - 1)).append(parts[i]));
        var result = sb.toString();
        return result.substring(1, result.length() - 1);
    }

    private String getReplacement(List<ErrorParamDto> params, int index) {
        if (params.size() <= index) {
            return DELIMITER;
        }
        var param = params.get(index);
        if (param instanceof BaseEntityErrorParamDto baseEntityErrorParamDto) {
            return WITH_ID + baseEntityErrorParamDto.getId();
        }
        if (param instanceof ObjectErrorParamDto objectErrorParamDto) {
            return objectErrorParamDto.getValue();
        }
        return DELIMITER;
    }
}
