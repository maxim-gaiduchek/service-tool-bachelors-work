package ust.servicetool.service.security.notification.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ust.servicetool.common.services.amqp.config.properties.RabbitMqQueues;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendPasswordRecoveryEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendRegistrationLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.service.security.notification.service.NotificationService;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final RabbitMqQueues rabbitMqQueues;
    private final AmqpService amqpService;

    @Override
    public void sendCredentials(SendCredentialsEmailRequestDto requestDto) {
        amqpService.sendAfterCommit(rabbitMqQueues.notification().sendCredentials(), requestDto);
    }

    @Override
    public void sendRegistrationLink(SendRegistrationLinkEmailRequestDto requestDto) {
        amqpService.sendAfterCommit(rabbitMqQueues.notification().sendRegistrationLink(), requestDto);
    }

    @Override
    public void sendPasswordRecovery(SendPasswordRecoveryEmailRequestDto requestDto) {
        amqpService.sendAfterCommit(rabbitMqQueues.notification().sendPasswordRecovery(), requestDto);
    }
}
