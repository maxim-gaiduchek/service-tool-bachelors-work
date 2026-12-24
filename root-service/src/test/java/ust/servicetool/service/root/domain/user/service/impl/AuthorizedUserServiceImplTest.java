package ust.servicetool.service.root.domain.user.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.service.UserService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorizedUserServiceImplTest {

    @Mock
    private SecurityProvider securityProvider;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthorizedUserServiceImpl authorizedUserService;

    @Test
    void getAuthorizedUser_shouldReturnAuthorizedUser() {
        var userId = 1L;
        var user = User.builder()
                .id(userId)
                .build();

        when(securityProvider.fetchUserId()).thenReturn(userId);
        when(userService.getByIdOrThrow(userId)).thenReturn(user);

        var result = authorizedUserService.getAuthorizedUser();

        assertThat(result).isSameAs(user);
        verify(securityProvider).fetchUserId();
        verify(userService).getByIdOrThrow(userId);
    }

    @Test
    void getAuthorizedUser_shouldThrowException_whenUserDoesNotExist() {
        var userId = 1L;

        when(securityProvider.fetchUserId()).thenReturn(userId);
        when(userService.getByIdOrThrow(userId))
                .thenThrow(new EntityNotFoundException(null));

        assertThatThrownBy(() -> authorizedUserService.getAuthorizedUser())
                .isInstanceOf(EntityNotFoundException.class);

        verify(securityProvider).fetchUserId();
        verify(userService).getByIdOrThrow(userId);
    }

    @Test
    void findAuthorizedUser_shouldReturnAuthorizedUser_whenUserIsAuthenticated() {
        var userId = 1L;
        var user = User.builder()
                .id(userId)
                .build();

        when(securityProvider.fetchUserAuth()).thenReturn(JwtAuthentication.builder().userId(userId).build());
        when(userService.getByIdOrThrow(userId)).thenReturn(user);

        assertThat(authorizedUserService.findAuthorizedUser()).containsSame(user);
    }

    @Test
    void findAuthorizedUser_shouldReturnEmpty_whenThereIsNoAuthentication() {
        when(securityProvider.fetchUserAuth()).thenReturn(null);

        assertThat(authorizedUserService.findAuthorizedUser()).isEmpty();

        verifyNoInteractions(userService);
    }

    @Test
    void findAuthorizedUser_shouldThrowException_whenAuthenticatedUserDoesNotExist() {
        var userId = 1L;

        when(securityProvider.fetchUserAuth()).thenReturn(JwtAuthentication.builder().userId(userId).build());
        when(userService.getByIdOrThrow(userId))
                .thenThrow(new EntityNotFoundException(null));

        assertThatThrownBy(() -> authorizedUserService.findAuthorizedUser())
                .isInstanceOf(EntityNotFoundException.class);
    }
}
