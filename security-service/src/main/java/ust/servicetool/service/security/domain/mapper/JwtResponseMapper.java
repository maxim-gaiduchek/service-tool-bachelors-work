package ust.servicetool.service.security.domain.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.security.domain.JwtResponseDto;
import org.mapstruct.Mapper;

@Mapper(config = DefaultMapperConfiguration.class)
public interface JwtResponseMapper {

    JwtResponseDto buildDto(String accessToken, String refreshToken, Long userId);
}
