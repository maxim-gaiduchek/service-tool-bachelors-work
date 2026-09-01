package ust.servicetool.service.security.notification.service.impl;

import ust.servicetool.common.services.amqp.domain.notification.dto.SendAuthLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.service.security.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    @Value("${rabbitmq.queues.notification.send-credentials}")
    private String notificationCredentialsQueue;
    @Value("${rabbitmq.queues.notification.send-auth-link}")
    private String notificationAuthLinkQueue;

    private final AmqpService amqpService;

    @Override
    public void sendCredentials(SendCredentialsEmailRequestDto requestDto) {
        amqpService.register(notificationCredentialsQueue, requestDto);
    }

    @Override
    public void sendAuthLink(SendAuthLinkEmailRequestDto requestDto) {
        amqpService.register(notificationAuthLinkQueue, requestDto);
    }
}
