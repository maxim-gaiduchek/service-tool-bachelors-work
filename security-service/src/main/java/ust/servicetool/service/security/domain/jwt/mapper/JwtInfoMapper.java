package ust.servicetool.service.security.domain.jwt.mapper;

import org.mapstruct.Mapper;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.security.domain.jwt.dto.JwtInfoDto;

@Mapper(config = DefaultMapperConfiguration.class)
public interface JwtInfoMapper {

    JwtInfoDto buildInfoDto(String accessToken, String refreshToken, Long userId);
}
