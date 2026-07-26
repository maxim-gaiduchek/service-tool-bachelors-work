package ust.servicetool.common.services.domain.count.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.count.dto.CountDto;
import org.mapstruct.Mapper;

@Mapper(config = DefaultMapperConfiguration.class)
public interface CountMapper {

    CountDto build(Long count);
}
