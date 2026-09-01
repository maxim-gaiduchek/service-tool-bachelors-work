package ust.servicetool.service.root.service.impl;

import ust.servicetool.common.services.amqp.domain.security.dto.UserCredentialsDto;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.service.root.service.SecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SecurityServiceImpl implements SecurityService {

    @Value("${rabbitmq.queues.security.create-credentials}")
    private String securityCreateCredentialsQueue;
    @Value("${rabbitmq.queues.security.update-credentials}")
    private String securityUpdateCredentialsQueue;

    private final AmqpService amqpService;

    @Override
    public void sendCreateCredentials(UserCredentialsDto credentialsDto) {
        amqpService.register(securityCreateCredentialsQueue, credentialsDto);
    }

    @Override
    public void sendUpdateCredentials(UserCredentialsDto credentialsDto) {
        amqpService.register(securityUpdateCredentialsQueue, credentialsDto);
    }
}
