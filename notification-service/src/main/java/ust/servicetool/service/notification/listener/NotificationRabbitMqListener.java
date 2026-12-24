package ust.servicetool.service.notification.listener;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ust.servicetool.common.services.amqp.domain.notification.dto.EmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendPasswordRecoveryEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendRegistrationLinkEmailRequestDto;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.notification.exception.code.EmailExceptionCode;
import ust.servicetool.service.notification.service.NotificationService;

import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationRabbitMqListener {

    private final NotificationService notificationService;
    private final Validator validator;

    @RabbitListener(queues = "${rabbitmq.queues.notification.send-credentials}")
    public void handleSendCredentials(SendCredentialsEmailRequestDto requestDto) {
        log.info("Received credentials email event");
        validate(requestDto);
        notificationService.sendCredentials(requestDto);
    }

    @RabbitListener(queues = "${rabbitmq.queues.notification.send-registration-link}")
    public void handleSendRegistrationLink(SendRegistrationLinkEmailRequestDto requestDto) {
        log.info("Received registration link email event");
        validate(requestDto);
        notificationService.sendRegistrationLink(requestDto);
    }

    @RabbitListener(queues = "${rabbitmq.queues.notification.send-password-recovery}")
    public void handleSendPasswordRecovery(SendPasswordRecoveryEmailRequestDto requestDto) {
        log.info("Received password recovery email event");
        validate(requestDto);
        notificationService.sendPasswordRecovery(requestDto);
    }

    @RabbitListener(queues = "${rabbitmq.queues.notification.send-new-service-request}")
    public void handleNewServiceRequest(SendNewServiceRequestEmailRequestDto requestDto) {
        log.info("Received new service request email event for service request {}",
                requestDto.getServiceRequestId());
        validate(requestDto);
        notificationService.sendNewServiceRequest(requestDto);
    }

    private void validate(EmailRequestDto requestDto) {
        var violations = validator.validate(requestDto);
        if (violations.isEmpty()) {
            return;
        }
        var invalidFields = violations.stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .sorted()
                .collect(Collectors.joining(", "));
        log.warn("Email request {} has invalid fields: {}", requestDto.getClass().getSimpleName(), invalidFields);
        throw new ValidationException(EmailExceptionCode.EMAIL_REQUEST_IS_INVALID);
    }
}
