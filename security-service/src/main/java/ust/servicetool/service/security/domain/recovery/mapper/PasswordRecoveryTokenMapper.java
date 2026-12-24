package ust.servicetool.service.security.domain.recovery.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendPasswordRecoveryEmailRequestDto;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.recovery.PasswordRecoveryToken;

import java.time.ZonedDateTime;

@Mapper(config = DefaultMapperConfiguration.class)
public interface PasswordRecoveryTokenMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "userAuth", source = "userAuth")
    @Mapping(target = "tokenHash", source = "tokenHash")
    @Mapping(target = "expiresAt", source = "expiresAt")
    @Mapping(target = "used", source = "used")
    PasswordRecoveryToken buildEntity(UserAuth userAuth, String tokenHash, ZonedDateTime expiresAt, Boolean used);

    SendPasswordRecoveryEmailRequestDto buildEmailRequestDto(String token, String to, Long validityDays);
}
