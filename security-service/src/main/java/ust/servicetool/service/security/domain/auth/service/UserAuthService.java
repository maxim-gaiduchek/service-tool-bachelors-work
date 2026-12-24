package ust.servicetool.service.security.domain.auth.service;

import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.service.security.domain.auth.UserAuth;

import java.util.Optional;

public interface UserAuthService {

    Optional<UserAuth> findByUserId(Long userId);

    Optional<UserAuth> findByUserIdAndAuthEnabled(Long userId);

    Optional<UserAuth> findByLoginAndAuthEnabled(String login);

    Optional<UserAuth> findByEmailAndAuthEnabled(String email);

    UserAuth getByUserIdOrThrow(Long userId);

    UserAuth getByEmailAndAuthEnabledOrThrow(String email);

    UserAuth create(UserCredentialsDto userCredentialsDto);

    UserAuth update(UserCredentialsDto userCredentialsDto);

    UserAuth updateUserInfo(UserUpdateDto userUpdateDto);

    UserAuth enableAuth(UserAuth userAuth, String rawPassword);

    UserAuth upgradeUserPasswordEncoding(UserAuth userAuth, String rawPassword);
}
