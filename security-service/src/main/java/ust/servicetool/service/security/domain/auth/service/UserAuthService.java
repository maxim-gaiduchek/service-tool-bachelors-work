package ust.servicetool.service.security.domain.auth.service;

import ust.servicetool.common.services.amqp.domain.security.dto.UserCredentialsDto;
import ust.servicetool.service.security.domain.auth.UserAuth;

import java.util.Optional;

public interface UserAuthService {

    Optional<UserAuth> findByLogin(String login);

    Optional<UserAuth> findByUserIdAndAuthEnabled(Long userId);

    Optional<UserAuth> findByUserId(Long userId);

    UserAuth getByUserIdOrThrow(Long userId);

    UserAuth create(UserCredentialsDto userCredentialsDto);

    UserAuth update(UserCredentialsDto userCredentialsDto);
}
