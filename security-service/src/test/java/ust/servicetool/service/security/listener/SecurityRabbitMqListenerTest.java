package ust.servicetool.service.security.listener;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityRabbitMqListenerTest {

    private static final Long USER_ID = 7L;

    @Mock
    private UserAuthService userAuthService;

    private SecurityRabbitMqListener listener;

    @BeforeEach
    void setUp() {
        listener = new SecurityRabbitMqListener(userAuthService);
    }

    @Test
    void handleUserUpdateEvent_shouldUpdateUserInfo_whenUserHasCredentials() {
        var userUpdateDto = UserUpdateDto.builder().id(USER_ID).build();
        when(userAuthService.findByUserId(USER_ID)).thenReturn(Optional.of(UserAuth.builder().userId(USER_ID).build()));

        listener.handleUserUpdateEvent(userUpdateDto);

        verify(userAuthService).updateUserInfo(userUpdateDto);
    }

    @Test
    void handleUserUpdateEvent_shouldSkipEvent_whenUserHasNoCredentials() {
        var userUpdateDto = UserUpdateDto.builder().id(USER_ID).build();
        when(userAuthService.findByUserId(USER_ID)).thenReturn(Optional.empty());

        listener.handleUserUpdateEvent(userUpdateDto);

        verify(userAuthService, never()).updateUserInfo(any());
    }
}
