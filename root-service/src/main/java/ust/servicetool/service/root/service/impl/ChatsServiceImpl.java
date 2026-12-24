package ust.servicetool.service.root.service.impl;

import ust.servicetool.common.services.amqp.domain.chats.dto.ServiceRequestCloseDto;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.service.root.service.ChatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatsServiceImpl implements ChatsService {

    @Value("${rabbitmq.queues.chats.update-service-request-closed}")
    private String chatsServiceRequestClosedQueue;

    private final AmqpService amqpService;

    @Override
    public void sendServiceRequestClosed(Long serviceRequestId, boolean closed) {
        var serviceRequestClosedDto = ServiceRequestCloseDto.builder()
                .serviceRequestId(serviceRequestId)
                .closed(closed)
                .build();
        amqpService.sendAfterCommit(chatsServiceRequestClosedQueue, serviceRequestClosedDto);
    }
}
