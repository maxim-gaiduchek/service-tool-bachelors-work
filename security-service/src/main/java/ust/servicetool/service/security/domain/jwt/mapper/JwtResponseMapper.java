package ust.servicetool.service.security.domain.jwt.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.security.domain.jwt.dto.JwtInfoDto;
import ust.servicetool.service.security.domain.jwt.dto.JwtResponseDto;

@Mapper(config = DefaultMapperConfiguration.class)
public interface JwtResponseMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "accessToken", source = "accessToken")
    @Mapping(target = "userId", source = "userId")
    JwtResponseDto toResponseDto(JwtInfoDto jwtInfoDto);
}
