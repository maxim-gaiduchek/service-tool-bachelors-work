package ust.servicetool.service.notification.listener;

import ust.servicetool.common.services.amqp.domain.notification.dto.SendAuthLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;
import ust.servicetool.service.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationRabbitMqListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = "${rabbitmq.queues.notification.send-credentials}")
    public void handleSendCredentials(SendCredentialsEmailRequestDto requestDto) {
        log.info("Received credentials email event for {}", requestDto.getTo());
        notificationService.sendCredentials(requestDto);
    }

    @RabbitListener(queues = "${rabbitmq.queues.notification.send-auth-link}")
    public void handleSendAuthLink(SendAuthLinkEmailRequestDto requestDto) {
        log.info("Received auth link email event for {}", requestDto.getTo());
        notificationService.sendAuthLink(requestDto);
    }

    @RabbitListener(queues = "${rabbitmq.queues.notification.send-new-service-request}")
    public void handleNewServiceRequest(SendNewServiceRequestEmailRequestDto requestDto) {
        log.info("Received new service request email event for {}", requestDto.getTo());
        notificationService.sendNewServiceRequest(requestDto);
    }
}
