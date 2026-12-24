package ust.servicetool.service.root.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.service.root.client.SecurityClient;
import ust.servicetool.service.root.service.SecurityService;

@Service
@RequiredArgsConstructor
public class SecurityServiceImpl implements SecurityService {

    @Value("${rabbitmq.queues.security.create-credentials}")
    private String securityCreateCredentialsQueue;
    @Value("${rabbitmq.queues.security.update-credentials}")
    private String securityUpdateCredentialsQueue;

    private final AmqpService amqpService;
    private final SecurityClient securityClient;

    @Override
    public void sendCreateCredentialsToQueue(UserCredentialsDto credentialsDto) {
        amqpService.send(securityCreateCredentialsQueue, credentialsDto);
    }

    @Override
    public void sendUpdateCredentialsToQueue(UserCredentialsDto credentialsDto) {
        amqpService.send(securityUpdateCredentialsQueue, credentialsDto);
    }

    @Override
    public void createCredentials(UserCredentialsDto credentialsDto) {
        securityClient.createUserAuth(credentialsDto);
    }

    @Override
    public void updateCredentials(UserCredentialsDto credentialsDto) {
        securityClient.updateUserAuth(credentialsDto);
    }

    @Override
    public void checkEmailAvailability(Long userId, String email) {
        securityClient.checkEmailAvailability(UserCredentialsDto.builder()
                .userId(userId)
                .email(email)
                .build());
    }
}
