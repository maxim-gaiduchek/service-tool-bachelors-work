package ust.servicetool.service.root.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;
import ust.servicetool.service.root.domain.user.service.UserService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RootRabbitMqListener {

    private final UserService userService;

    @RabbitListener(queues = "${rabbitmq.queues.root.user-auth-update-event}")
    public void handleUserUpdateEvent(UserAuthUpdateDto userAuthUpdateDto) {
        log.info("Received user auth update event");
        userService.updateUserAuthInfo(userAuthUpdateDto);
    }
}
