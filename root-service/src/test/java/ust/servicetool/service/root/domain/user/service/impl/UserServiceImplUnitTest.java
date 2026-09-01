package ust.servicetool.service.root.domain.user.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.amqp.domain.security.dto.UserCredentialsDto;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.mapper.UserMapper;
import ust.servicetool.service.root.service.SecurityService;

import java.util.EnumSet;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplUnitTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private SecurityService securityService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void createCredentials_shouldBuildCredentialsDtoAndSendCreateCredentials() {
        var user = User.builder()
                .id(1L)
                .email("user@example.com")
                .roles(EnumSet.of(Role.ROLE_ADMIN))
                .currentRole(Role.ROLE_ADMIN)
                .build();

        var authEnabled = true;
        var login = "test.login";
        var password = "test.password";
        var sendMail = true;
        var generatePassword = false;

        var credentialsDto = UserCredentialsDto.builder().build();

        when(userMapper.buildCredentialsDto(
                user.getId(),
                true,
                login,
                password,
                user.getEmail(),
                sendMail,
                generatePassword
        )).thenReturn(credentialsDto);

        userService.createCredentials(user, authEnabled, login, password, sendMail, generatePassword);

        verify(userMapper).buildCredentialsDto(
                user.getId(),
                true,
                login,
                password,
                user.getEmail(),
                sendMail,
                generatePassword
        );
        verify(securityService).sendCreateCredentials(credentialsDto);
    }

    @Test
    void updateCredentials_shouldBuildCredentialsDtoAndSendUpdateCredentials() {
        var user = User.builder()
                .id(2L)
                .email("updated@example.com")
                .roles(EnumSet.of(Role.ROLE_SERVICE_MANAGER))
                .currentRole(Role.ROLE_SERVICE_MANAGER)
                .build();

        var authEnabled = true;
        var login = "updated.login";
        var password = "updated.password";
        var generatePassword = true;

        var credentialsDto = UserCredentialsDto.builder().build();

        when(userMapper.buildCredentialsDto(
                user.getId(),
                true,
                login,
                password,
                user.getEmail(),
                generatePassword
        )).thenReturn(credentialsDto);

        userService.updateCredentials(user, true, authEnabled, login, password, generatePassword);

        verify(userMapper).buildCredentialsDto(
                user.getId(),
                true,
                login,
                password,
                user.getEmail(),
                generatePassword
        );
        verify(securityService).sendUpdateCredentials(credentialsDto);
    }

    @Test
    void createCredentials_shouldNotValidateLoginAndPassword_whenAuthDisabled() {
        var user = User.builder()
                .id(3L)
                .email("disabled@example.com")
                .roles(EnumSet.of(Role.ROLE_ADMIN))
                .currentRole(Role.ROLE_ADMIN)
                .build();

        var credentialsDto = UserCredentialsDto.builder().build();

        when(userMapper.buildCredentialsDto(
                user.getId(),
                true,
                null,
                null,
                user.getEmail(),
                false,
                false
        )).thenReturn(credentialsDto);

        userService.createCredentials(
                user,
                false,
                null,
                null,
                false,
                false
        );

        verify(userMapper).buildCredentialsDto(
                user.getId(),
                true,
                null,
                null,
                user.getEmail(),
                false,
                false
        );
        verify(securityService).sendCreateCredentials(credentialsDto);
    }

    @Test
    void createCredentials_shouldThrowValidationException_whenAuthEnabledAndLoginOrPasswordIsBlank() {
        var user = User.builder()
                .id(4L)
                .email("invalid@example.com")
                .roles(EnumSet.of(Role.ROLE_ADMIN))
                .currentRole(Role.ROLE_ADMIN)
                .build();

        assertThatThrownBy(() -> userService.createCredentials(
                user,
                true,
                " ",
                "password",
                true,
                false
        )).isInstanceOf(ValidationException.class);

        verifyNoInteractions(userMapper, securityService);
    }

    @Test
    void updateCredentials_shouldThrowValidationException_whenAuthEnabledAndPasswordIsBlankAndPasswordIsNotGenerated() {
        var user = User.builder()
                .id(5L)
                .email("invalid-password@example.com")
                .roles(EnumSet.of(Role.ROLE_SERVICE_MANAGER))
                .currentRole(Role.ROLE_SERVICE_MANAGER)
                .build();

        assertThatThrownBy(() -> userService.updateCredentials(
                user,
                true,
                true,
                "valid.login",
                " ",
                false
        )).isInstanceOf(ValidationException.class);

        verifyNoInteractions(userMapper, securityService);
    }
}
