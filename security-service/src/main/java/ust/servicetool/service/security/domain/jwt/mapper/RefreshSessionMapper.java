package ust.servicetool.service.security.domain.jwt.mapper;

import org.mapstruct.Mapper;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.security.domain.jwt.RefreshSession;

import java.time.LocalDateTime;

@Mapper(config = DefaultMapperConfiguration.class)
public interface RefreshSessionMapper {

    RefreshSession buildEntity(Long userId, LocalDateTime expiresAt);
}
