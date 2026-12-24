package ust.servicetool.service.root.domain.user.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ust.servicetool.common.services.amqp.config.properties.RabbitMqExchanges;
import ust.servicetool.common.services.amqp.config.properties.RabbitMqRoutingKeys;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.service.root.domain.user.service.UserEventProducer;

@Service
@RequiredArgsConstructor
public class UserEventProducerImpl implements UserEventProducer {

    private final AmqpService amqpService;
    private final RabbitMqExchanges rabbitMqExchanges;
    private final RabbitMqRoutingKeys rabbitMqRoutingKeys;

    @Override
    public void publishUserUpdateEvent(UserUpdateDto userUpdateDto) {
        amqpService.sendAfterCommit(rabbitMqExchanges.user().events(), rabbitMqRoutingKeys.user().updateEvents(),
                userUpdateDto);
    }
}
