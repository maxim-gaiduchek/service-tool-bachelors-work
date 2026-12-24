package ust.servicetool.service.security.domain.auth.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserAuthPasswordMigrationService implements ApplicationRunner {

    private static final String ENCODING_PREFIX = "$argon2";

    private final UserAuthRepository userAuthRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var userAuthsToUpdate = userAuthRepository.findAll().stream()
                .filter(this::isPasswordEncodingRequired)
                .map(this::upgradePassword)
                .toList();
        if (!userAuthsToUpdate.isEmpty()) {
            userAuthRepository.saveAll(userAuthsToUpdate);
        }
        log.info("Updated password encoding for {} users", userAuthsToUpdate.size());
    }

    private boolean isPasswordEncodingRequired(UserAuth userAuth) {
        var password = userAuth.getPassword();
        return StringUtils.isNotBlank(password) && !password.startsWith(ENCODING_PREFIX);
    }

    private UserAuth upgradePassword(UserAuth userAuth) {
        var password = userAuth.getPassword();
        var encodedPassword = passwordEncoder.encode(password);
        userAuth.setPassword(encodedPassword);
        return userAuth;
    }
}
