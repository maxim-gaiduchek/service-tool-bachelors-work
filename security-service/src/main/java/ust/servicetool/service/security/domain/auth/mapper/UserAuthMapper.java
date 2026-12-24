package ust.servicetool.service.security.domain.auth.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.security.domain.user.dto.UserDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendRegistrationLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.dto.UserAuthDto;

@Mapper(config = DefaultMapperConfiguration.class)
public interface UserAuthMapper {

    UserAuthDto buildDto(String login, UserDto user);

    UserAuthDto toDto(UserAuth userAuth);

    SendCredentialsEmailRequestDto toCredentialsEmailRequestDto(String to, String login, String password);

    SendRegistrationLinkEmailRequestDto toRegistrationLinkEmailRequestDto(String to, String token,
                                                                          Long validityDays);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "authEnabled", source = "userCredentialsDto.authEnabled")
    @Mapping(target = "userId", source = "userCredentialsDto.userId")
    @Mapping(target = "login", source = "userCredentialsDto.login")
    @Mapping(target = "email", source = "userCredentialsDto.email")
    @Mapping(target = "password", source = "password")
    UserAuth toEntity(UserCredentialsDto userCredentialsDto, String password);

    UserAuth buildEntity(Long userId, String login, String email, boolean authEnabled);

    UserAuth buildEntity(Long userId, String login, String password, String email, boolean authEnabled);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "authEnabled", source = "userCredentialsDto.authEnabled")
    void updateUserCredentials(@MappingTarget UserAuth userAuth, UserCredentialsDto userCredentialsDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "password", source = "password")
    @Mapping(target = "authEnabled", source = "authEnabled")
    void updatePasswordAndAuthEnabled(@MappingTarget UserAuth userAuth, String password, boolean authEnabled);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "email", source = "email")
    void updateUserInfo(@MappingTarget UserAuth userAuth, UserUpdateDto userUpdateDto);

    UserAuthUpdateDto toUserAuthUpdateDto(UserAuth userAuth);
}
