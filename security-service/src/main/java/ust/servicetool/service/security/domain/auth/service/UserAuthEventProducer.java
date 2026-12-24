package ust.servicetool.service.security.domain.auth.service;

import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;

public interface UserAuthEventProducer {

    void publishUserAuthUpdateEvent(UserAuthUpdateDto userAuthUpdateDto);
}
