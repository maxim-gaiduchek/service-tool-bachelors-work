package ust.servicetool.service.security.domain.auth.mapper;

import ust.servicetool.common.services.amqp.domain.notification.dto.SendAuthLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.security.dto.UserCredentialsDto;
import ust.servicetool.common.security.domain.user.dto.UserDto;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.dto.UserAuthDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = DefaultMapperConfiguration.class)
public interface UserAuthMapper {

    UserAuthDto buildDto(String login, UserDto user);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "authEnabled", source = "userCredentialsDto.authEnabled")
    @Mapping(target = "userId", source = "userCredentialsDto.userId")
    @Mapping(target = "login", source = "userCredentialsDto.login")
    @Mapping(target = "password", source = "password")
    UserAuth toEntity(UserCredentialsDto userCredentialsDto, String password);

    SendCredentialsEmailRequestDto toCredentialsEmailRequestDto(String to, String login, String password);

    SendAuthLinkEmailRequestDto toAuthLinkEmailRequestDto(String to, String token);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "authEnabled", source = "userCredentialsDto.authEnabled")
    @Mapping(target = "userId", source = "userCredentialsDto.userId")
    @Mapping(target = "login", source = "userCredentialsDto.login")
    @Mapping(target = "password", source = "password")
    void update(@MappingTarget UserAuth userAuth, UserCredentialsDto userCredentialsDto, String password);
}
