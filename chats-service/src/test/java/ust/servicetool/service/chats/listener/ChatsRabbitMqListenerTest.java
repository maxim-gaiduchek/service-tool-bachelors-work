package ust.servicetool.service.chats.listener;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.service.chats.domain.chat.service.ChatService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ChatsRabbitMqListenerTest {

    private static final Long USER_ID = 7L;

    @Mock
    private ChatService chatService;

    private ChatsRabbitMqListener chatsRabbitMqListener;

    @BeforeEach
    void setUp() {
        chatsRabbitMqListener = new ChatsRabbitMqListener(chatService);
    }

    @Test
    void handleUserUpdateEvent_shouldProcessUserDeleted_whenUserIsDeleted() {
        var userUpdateDto = UserUpdateDto.builder().id(USER_ID).deleted(true).build();

        chatsRabbitMqListener.handleUserUpdateEvent(userUpdateDto);

        verify(chatService).processUserDeleted(USER_ID);
    }

    @Test
    void handleUserUpdateEvent_shouldIgnoreEvent_whenUserIsNotDeleted() {
        var userUpdateDto = UserUpdateDto.builder().id(USER_ID).deleted(false).build();

        chatsRabbitMqListener.handleUserUpdateEvent(userUpdateDto);

        verify(chatService, never()).processUserDeleted(any());
    }

    @Test
    void handleUserUpdateEvent_shouldIgnoreEvent_whenDeletedIsNull() {
        var userUpdateDto = UserUpdateDto.builder().id(USER_ID).build();

        chatsRabbitMqListener.handleUserUpdateEvent(userUpdateDto);

        verify(chatService, never()).processUserDeleted(any());
    }
}
