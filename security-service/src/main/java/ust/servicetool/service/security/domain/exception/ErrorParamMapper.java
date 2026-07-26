package ust.servicetool.service.security.domain.exception;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.error.mapper.AbstractErrorParamMapper;
import org.mapstruct.Mapper;

@Mapper(config = DefaultMapperConfiguration.class)
public abstract class ErrorParamMapper extends AbstractErrorParamMapper {
}
