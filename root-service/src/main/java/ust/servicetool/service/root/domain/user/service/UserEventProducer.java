package ust.servicetool.service.root.domain.user.service;

import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;

public interface UserEventProducer {

    void publishUserUpdateEvent(UserUpdateDto userUpdateDto);
}
