package ust.servicetool.common.services.amqp.service.impl;

import ust.servicetool.common.services.amqp.service.AmqpService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RabbitMqServiceImpl implements AmqpService {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void register(String queueName, Object obj) {
        rabbitTemplate.convertAndSend(queueName, obj);
    }
}
