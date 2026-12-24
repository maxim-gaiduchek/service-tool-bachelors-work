package ust.servicetool.service.security.domain.auth.strategy.registration;

import ust.servicetool.common.security.domain.UserRegistrationType;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.service.security.domain.auth.UserAuth;

public interface UserRegistrationStrategy {

    UserAuth createAndSaveUserAuth(UserCredentialsDto userCredentialsDto);

    UserRegistrationType getRegistrationType();
}
