package ust.servicetool.common.services.validation.mapper;

import org.mapstruct.Mapper;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.validation.dto.ValidDto;

@Mapper(config = DefaultMapperConfiguration.class)
public interface ValidMapper {

    ValidDto toDto(Boolean valid);
}
