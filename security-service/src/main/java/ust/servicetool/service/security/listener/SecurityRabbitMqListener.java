package ust.servicetool.service.security.listener;

import ust.servicetool.common.services.amqp.domain.security.dto.UserCredentialsDto;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityRabbitMqListener {

    private final UserAuthService userAuthService;

    @RabbitListener(queues = "${rabbitmq.queues.security.create-credentials}")
    public void handleCreateCredentials(UserCredentialsDto credentialsDto) {
        log.info("Received user credentials creation");
        try {
            userAuthService.create(credentialsDto);
        } catch (Exception e) {
            log.error("Error creating credentials", e);
        }
    }

    @RabbitListener(queues = "${rabbitmq.queues.security.update-credentials}")
    public void handleUpdateCredentials(UserCredentialsDto credentialsDto) {
        log.info("Received user credentials update");
        try {
            userAuthService.update(credentialsDto);
        } catch (Exception e) {
            log.error("Error updating credentials", e);
        }
    }
}
