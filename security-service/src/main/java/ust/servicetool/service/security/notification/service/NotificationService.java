package ust.servicetool.service.security.notification.service;

import ust.servicetool.common.services.amqp.domain.notification.dto.SendAuthLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;

public interface NotificationService {

    void sendCredentials(SendCredentialsEmailRequestDto requestDto);

    void sendAuthLink(SendAuthLinkEmailRequestDto requestDto);
}
