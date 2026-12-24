package ust.servicetool.service.security.domain.exception;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.error.mapper.AbstractErrorParamMapper;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.exception.dto.param.UserAuthErrorParamDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = DefaultMapperConfiguration.class)
public abstract class ErrorParamMapper extends AbstractErrorParamMapper {

    @Override
    protected void beforeInit() {
        register(UserAuth.class, this::mapUserAuthToParamDto);
    }

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "authEnabled", source = "authEnabled")
    protected abstract UserAuthErrorParamDto mapUserAuthToParamDto(UserAuth userAuth);
}
