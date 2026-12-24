package ust.servicetool.service.security.domain.auth.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.security.domain.auth.exception.code.UserAuthExceptionCode;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;

@Service
@RequiredArgsConstructor
public class UserAuthUtilsService {

    private final UserAuthRepository userAuthRepository;

    public void checkLoginExistence(String login, Long userId) {
        if (login == null) {
            throw new ValidationException(UserAuthExceptionCode.LOGIN_OR_PASSWORD_ARE_EMPTY);
        }
        if (userId == null && userAuthRepository.existsByLogin(login)) {
            throw new ValidationException(UserAuthExceptionCode.LOGIN_ALREADY_EXISTS);
        }
        if (userId != null && userAuthRepository.existsByLoginAndUserIdNot(login, userId)) {
            throw new ValidationException(UserAuthExceptionCode.LOGIN_ALREADY_EXISTS);
        }
    }

    public void checkEmailExistence(String email, Long userId) {
        if (userId == null && userAuthRepository.existsByEmail(email)) {
            throw new ValidationException(UserAuthExceptionCode.EMAIL_ALREADY_EXISTS);
        }
        if (userId != null && userAuthRepository.existsByEmailAndUserIdNot(email, userId)) {
            throw new ValidationException(UserAuthExceptionCode.EMAIL_ALREADY_EXISTS);
        }
    }
}
