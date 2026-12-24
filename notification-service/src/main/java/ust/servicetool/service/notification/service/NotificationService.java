package ust.servicetool.service.notification.service;

import ust.servicetool.common.services.amqp.domain.notification.dto.SendRegistrationLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendPasswordRecoveryEmailRequestDto;

public interface NotificationService {

    void sendCredentials(SendCredentialsEmailRequestDto requestDto);

    void sendRegistrationLink(SendRegistrationLinkEmailRequestDto requestDto);

    void sendPasswordRecovery(SendPasswordRecoveryEmailRequestDto requestDto);

    void sendNewServiceRequest(SendNewServiceRequestEmailRequestDto requestDto);
}
