package ust.servicetool.service.root.domain.user.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.UserRegistrationType;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.user.mapper.UserMapper;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.service.UserEventProducer;
import ust.servicetool.service.root.service.SecurityService;

import java.util.EnumSet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static ust.servicetool.service.root.domain.user.datafactory.UserTestData.createTestUser;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ErrorParamMapper errorParamMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private SecurityService securityService;

    @Mock
    private UserEventProducer userEventProducer;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void createCredentials_shouldSetUserIdAndEmailAndSendCredentials() {
        var user = createTestUser(1, EnumSet.of(Role.ROLE_ADMIN), Role.ROLE_ADMIN);
        user.setId(1L);

        var credentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .login("test.login")
                .password("test.password")
                .generatePassword(false)
                .sendMail(true)
                .authEnabled(true)
                .build();

        var expectedDto = credentialsDto.toBuilder()
                .userId(user.getId())
                .email(user.getEmail())
                .build();

        userService.createCredentials(user, credentialsDto);

        verify(securityService).createCredentials(expectedDto);
    }

    @Test
    void createCredentials_shouldDoNothing_whenCredentialsDtoIsNull() {
        var user = createTestUser(2, EnumSet.of(Role.ROLE_ADMIN), Role.ROLE_ADMIN);

        userService.createCredentials(user, null);

        verifyNoInteractions(securityService);
    }

    @Test
    void updateCredentials_shouldSetUserIdAndSendUpdate_whenAuthEnabledChanges() {
        var user = createTestUser(3, EnumSet.of(Role.ROLE_ADMIN), Role.ROLE_ADMIN);
        user.setId(3L);

        var credentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .login("updated.login")
                .authEnabled(true)
                .build();

        var expectedDto = credentialsDto.toBuilder()
                .userId(user.getId())
                .build();

        userService.updateCredentials(user, credentialsDto, false);

        verify(securityService).updateCredentials(expectedDto);
    }

    @Test
    void updateCredentials_shouldDoNothing_whenAuthEnabledHasNotChanged() {
        var user = createTestUser(4, EnumSet.of(Role.ROLE_ADMIN), Role.ROLE_ADMIN);

        var credentialsDto = UserCredentialsDto.builder()
                .authEnabled(true)
                .build();

        userService.updateCredentials(user, credentialsDto, true);

        verify(securityService, never()).updateCredentials(any(UserCredentialsDto.class));
    }

    @Test
    void updateCredentials_shouldDoNothing_whenCredentialsDtoIsNull() {
        var user = createTestUser(5, EnumSet.of(Role.ROLE_ADMIN), Role.ROLE_ADMIN);

        userService.updateCredentials(user, null, false);

        verifyNoInteractions(securityService);
    }
}
