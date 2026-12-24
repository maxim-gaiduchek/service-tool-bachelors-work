package ust.servicetool.service.security.domain.auth.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ust.servicetool.common.services.amqp.config.properties.RabbitMqExchanges;
import ust.servicetool.common.services.amqp.config.properties.RabbitMqRoutingKeys;
import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.service.security.domain.auth.service.UserAuthEventProducer;

@Service
@RequiredArgsConstructor
public class UserAuthEventProducerImpl implements UserAuthEventProducer {

    private final AmqpService amqpService;
    private final RabbitMqExchanges rabbitMqExchanges;
    private final RabbitMqRoutingKeys rabbitMqRoutingKeys;

    @Override
    public void publishUserAuthUpdateEvent(UserAuthUpdateDto userAuthUpdateDto) {
        amqpService.send(rabbitMqExchanges.userAuth().events(), rabbitMqRoutingKeys.userAuth().updateEvents(),
                userAuthUpdateDto);
    }
}
