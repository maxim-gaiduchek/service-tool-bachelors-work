package ust.servicetool.service.security.domain.auth.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserAuthUtilsServiceTest {

    @Mock
    private UserAuthRepository userAuthRepository;

    @InjectMocks
    private UserAuthUtilsService userAuthUtilsService;

    @Test
    void checkLoginExistence_shouldNotThrow_whenLoginDoesNotExistAndUserIdIsNull() {
        var login = "test-login";
        when(userAuthRepository.existsByLogin(login)).thenReturn(false);

        assertThatCode(() -> userAuthUtilsService.checkLoginExistence(login, null))
                .doesNotThrowAnyException();

        verify(userAuthRepository).existsByLogin(login);
    }

    @Test
    void checkLoginExistence_shouldThrowValidationException_whenLoginIsNull() {
        assertThatThrownBy(() -> userAuthUtilsService.checkLoginExistence(null, null))
                .isInstanceOf(ValidationException.class);

        verify(userAuthRepository, never()).existsByLogin(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void checkLoginExistence_shouldThrowValidationException_whenLoginAlreadyExistsAndUserIdIsNull() {
        var login = "test-login";
        when(userAuthRepository.existsByLogin(login)).thenReturn(true);

        assertThatThrownBy(() -> userAuthUtilsService.checkLoginExistence(login, null))
                .isInstanceOf(ValidationException.class);

        verify(userAuthRepository).existsByLogin(login);
    }

    @Test
    void checkLoginExistence_shouldNotThrow_whenLoginDoesNotExistForAnotherUser() {
        var login = "test-login";
        var userId = 1L;
        when(userAuthRepository.existsByLoginAndUserIdNot(login, userId)).thenReturn(false);

        assertThatCode(() -> userAuthUtilsService.checkLoginExistence(login, userId))
                .doesNotThrowAnyException();

        verify(userAuthRepository).existsByLoginAndUserIdNot(login, userId);
    }

    @Test
    void checkLoginExistence_shouldThrowValidationException_whenLoginExistsForAnotherUser() {
        var login = "test-login";
        var userId = 1L;
        when(userAuthRepository.existsByLoginAndUserIdNot(login, userId)).thenReturn(true);

        assertThatThrownBy(() -> userAuthUtilsService.checkLoginExistence(login, userId))
                .isInstanceOf(ValidationException.class);

        verify(userAuthRepository).existsByLoginAndUserIdNot(login, userId);
    }

    @Test
    void checkEmailExistence_shouldNotThrow_whenEmailDoesNotExistAndUserIdIsNull() {
        var email = "test@example.com";
        when(userAuthRepository.existsByEmail(email)).thenReturn(false);

        assertThatCode(() -> userAuthUtilsService.checkEmailExistence(email, null))
                .doesNotThrowAnyException();

        verify(userAuthRepository).existsByEmail(email);
    }

    @Test
    void checkEmailExistence_shouldThrowValidationException_whenEmailAlreadyExistsAndUserIdIsNull() {
        var email = "test@example.com";
        when(userAuthRepository.existsByEmail(email)).thenReturn(true);

        assertThatThrownBy(() -> userAuthUtilsService.checkEmailExistence(email, null))
                .isInstanceOf(ValidationException.class);

        verify(userAuthRepository).existsByEmail(email);
    }

    @Test
    void checkEmailExistence_shouldNotThrow_whenEmailDoesNotExistForAnotherUser() {
        var email = "test@example.com";
        var userId = 1L;
        when(userAuthRepository.existsByEmailAndUserIdNot(email, userId)).thenReturn(false);

        assertThatCode(() -> userAuthUtilsService.checkEmailExistence(email, userId))
                .doesNotThrowAnyException();

        verify(userAuthRepository).existsByEmailAndUserIdNot(email, userId);
    }

    @Test
    void checkEmailExistence_shouldThrowValidationException_whenEmailExistsForAnotherUser() {
        var email = "test@example.com";
        var userId = 1L;
        when(userAuthRepository.existsByEmailAndUserIdNot(email, userId)).thenReturn(true);

        assertThatThrownBy(() -> userAuthUtilsService.checkEmailExistence(email, userId))
                .isInstanceOf(ValidationException.class);

        verify(userAuthRepository).existsByEmailAndUserIdNot(email, userId);
    }
}
