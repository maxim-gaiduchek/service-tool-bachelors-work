package ust.servicetool.service.security.listener;

import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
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
        userAuthService.create(credentialsDto);
    }

    @RabbitListener(queues = "${rabbitmq.queues.security.update-credentials}")
    public void handleUpdateCredentials(UserCredentialsDto credentialsDto) {
        log.info("Received user credentials update");
        userAuthService.update(credentialsDto);
    }

    @RabbitListener(queues = "${rabbitmq.queues.security.user-update-event}")
    public void handleUserUpdateEvent(UserUpdateDto userUpdateDto) {
        log.info("Received user update event");
        if (userAuthService.findByUserId(userUpdateDto.getId()).isEmpty()) {
            log.info("Skipped user update event for user {} without credentials", userUpdateDto.getId());
            return;
        }
        userAuthService.updateUserInfo(userUpdateDto);
    }
}
