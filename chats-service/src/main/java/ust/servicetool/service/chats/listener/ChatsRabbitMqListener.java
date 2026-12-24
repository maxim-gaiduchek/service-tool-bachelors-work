package ust.servicetool.service.chats.listener;

import ust.servicetool.common.services.amqp.domain.chats.dto.ServiceRequestCloseDto;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.service.chats.domain.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatsRabbitMqListener {

    private final ChatService chatService;

    @RabbitListener(queues = "${rabbitmq.queues.chats.update-service-request-closed}")
    public void handleServiceRequestClosed(ServiceRequestCloseDto serviceRequestCloseDto) {
        log.info("Received service request closed for request.id={}", serviceRequestCloseDto.getServiceRequestId());
        chatService.updateServiceRequestChatClosed(serviceRequestCloseDto.getServiceRequestId(),
                serviceRequestCloseDto.isClosed());
    }

    @RabbitListener(queues = "${rabbitmq.queues.chats.user-update-event}")
    public void handleUserUpdateEvent(UserUpdateDto userUpdateDto) {
        if (!Boolean.TRUE.equals(userUpdateDto.getDeleted())) {
            return;
        }
        log.info("Received user deleted event for user.id={}", userUpdateDto.getId());
        chatService.processUserDeleted(userUpdateDto.getId());
    }
}
