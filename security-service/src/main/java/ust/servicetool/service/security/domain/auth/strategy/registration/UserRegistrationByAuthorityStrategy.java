package ust.servicetool.service.security.domain.auth.strategy.registration;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.domain.UserRegistrationType;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.security.domain.user.utils.UserCredentialsUtils;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.utils.GenerationUtils;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.exception.code.UserAuthExceptionCode;
import ust.servicetool.service.security.domain.auth.mapper.UserAuthMapper;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.auth.utils.UserAuthUtilsService;
import ust.servicetool.service.security.notification.service.NotificationService;

@Component
@RequiredArgsConstructor
public class UserRegistrationByAuthorityStrategy implements UserRegistrationStrategy {

    private final UserAuthRepository userAuthRepository;
    private final UserAuthMapper userAuthMapper;
    private final UserAuthUtilsService userAuthUtilsService;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserAuth createAndSaveUserAuth(UserCredentialsDto userCredentialsDto) {
        var login = userCredentialsDto.getLogin();
        var email = userCredentialsDto.getEmail();
        var userId = userCredentialsDto.getUserId();
        userAuthUtilsService.checkLoginExistence(login, userId);
        userAuthUtilsService.checkEmailExistence(email, userId);
        checkCredentialsCreationPossibility(userCredentialsDto);
        var passwordPair = fetchOrGeneratePasswordAndHash(userCredentialsDto.getGeneratePassword(),
                userCredentialsDto.getPassword());
        var password = passwordPair.getLeft();
        var passwordHash = passwordPair.getRight();
        var userAuth = userAuthMapper.buildEntity(userId, login, passwordHash, email, true);
        var savedUserAuth = userAuthRepository.save(userAuth);
        sendCredentialsEmail(email, login, password);
        return savedUserAuth;
    }

    public void checkCredentialsCreationPossibility(UserCredentialsDto userCredentialsDto) {
        var login = userCredentialsDto.getLogin();
        var password = userCredentialsDto.getPassword();
        var generatePassword = userCredentialsDto.getGeneratePassword();
        if (UserCredentialsUtils.areCredentialsNotFull(login, password, generatePassword)) {
            throw new ValidationException(UserAuthExceptionCode.LOGIN_OR_PASSWORD_ARE_EMPTY);
        }
    }

    private Pair<String, String> fetchOrGeneratePasswordAndHash(Boolean generatePassword, String password) {
        String passwordToHash = password;
        if (Boolean.TRUE.equals(generatePassword)) {
            passwordToHash = GenerationUtils.generateUserPassword();
        }
        var passwordHash = passwordEncoder.encode(passwordToHash);
        return Pair.of(passwordToHash, passwordHash);
    }

    private void sendCredentialsEmail(String email, String login, String password) {
        var emailRequestDto = userAuthMapper.toCredentialsEmailRequestDto(email, login, password);
        notificationService.sendCredentials(emailRequestDto);
    }

    @Override
    public UserRegistrationType getRegistrationType() {
        return UserRegistrationType.AUTHORITY_REGISTRATION;
    }
}
