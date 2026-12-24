package ust.servicetool.service.security.domain.jwt.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshToken;

import java.time.LocalDateTime;

@Mapper(config = DefaultMapperConfiguration.class)
public interface RefreshTokenMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "session", source = "session")
    @Mapping(target = "tokenHash", source = "tokenHash")
    @Mapping(target = "expiresAt", source = "expiresAt")
    RefreshToken buildEntity(RefreshSession session, String tokenHash, LocalDateTime expiresAt);
}
