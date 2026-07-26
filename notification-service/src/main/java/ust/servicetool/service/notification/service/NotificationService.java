package ust.servicetool.service.notification.service;

import ust.servicetool.common.services.amqp.domain.notification.dto.SendAuthLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;

public interface NotificationService {

    void sendCredentials(SendCredentialsEmailRequestDto requestDto);

    void sendAuthLink(SendAuthLinkEmailRequestDto requestDto);

    void sendNewServiceRequest(SendNewServiceRequestEmailRequestDto requestDto);
}
