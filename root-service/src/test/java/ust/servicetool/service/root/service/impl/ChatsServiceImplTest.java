package ust.servicetool.service.root.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ust.servicetool.common.services.amqp.domain.chats.dto.ServiceRequestCloseDto;
import ust.servicetool.common.services.amqp.service.AmqpService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ChatsServiceImplTest {

    private static final String QUEUE = "chats.update-service-request-closed";

    @Mock
    private AmqpService amqpService;

    private ChatsServiceImpl chatsService;

    @BeforeEach
    void setUp() {
        chatsService = new ChatsServiceImpl(amqpService);
        ReflectionTestUtils.setField(chatsService, "chatsServiceRequestClosedQueue", QUEUE);
    }

    @Test
    void sendServiceRequestClosed_shouldSendEventOnlyAfterCommit() {
        chatsService.sendServiceRequestClosed(1L, true);

        var captor = ArgumentCaptor.forClass(ServiceRequestCloseDto.class);
        verify(amqpService).sendAfterCommit(eq(QUEUE), captor.capture());
        verify(amqpService, never()).send(anyString(), any());
        assertThat(captor.getValue().getServiceRequestId()).isEqualTo(1L);
    }
}
