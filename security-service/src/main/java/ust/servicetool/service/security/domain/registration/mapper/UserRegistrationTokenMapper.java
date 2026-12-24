package ust.servicetool.service.security.domain.registration.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.registration.UserRegistrationToken;
import ust.servicetool.service.security.domain.registration.dto.UserRegistrationUserInfoDto;

import java.time.ZonedDateTime;

@Mapper(config = DefaultMapperConfiguration.class)
public interface UserRegistrationTokenMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "userAuth", source = "userAuth")
    @Mapping(target = "tokenHash", source = "tokenHash")
    @Mapping(target = "expiresAt", source = "expiresAt")
    @Mapping(target = "used", source = "used")
    UserRegistrationToken buildEntity(UserAuth userAuth, String tokenHash, ZonedDateTime expiresAt, Boolean used);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "auth.login", source = "userAuth.login")
    UserRegistrationUserInfoDto toUserInfoDto(UserRegistrationToken userRegistrationToken);
}
