package ust.servicetool.common.services.amqp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import ust.servicetool.common.services.amqp.service.AmqpService;

@Service
@RequiredArgsConstructor
public class RabbitMqServiceImpl implements AmqpService {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void send(String routingKey, Object obj) {
        rabbitTemplate.convertAndSend(routingKey, obj);
    }

    @Override
    public void send(String exchange, String routingKey, Object obj) {
        rabbitTemplate.convertAndSend(exchange, routingKey, obj);
    }

    @Override
    public void sendAfterCommit(String routingKey, Object obj) {
        runAfterCommit(() -> send(routingKey, obj));
    }

    @Override
    public void sendAfterCommit(String exchange, String routingKey, Object obj) {
        runAfterCommit(() -> send(exchange, routingKey, obj));
    }

    private void runAfterCommit(Runnable sending) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            sending.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                sending.run();
            }
        });
    }
}
