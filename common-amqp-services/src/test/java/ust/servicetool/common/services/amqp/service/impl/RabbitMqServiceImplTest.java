package ust.servicetool.common.services.amqp.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class RabbitMqServiceImplTest {

    private static final String EXCHANGE = "user.events";
    private static final String ROUTING_KEY = "notification.send-test";
    private static final Object PAYLOAD = "payload";

    @Mock
    private RabbitTemplate rabbitTemplate;

    private RabbitMqServiceImpl rabbitMqService;

    @BeforeEach
    void setUp() {
        rabbitMqService = new RabbitMqServiceImpl(rabbitTemplate);
    }

    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void sendAfterCommit_shouldSendImmediately_whenNoTransactionIsActive() {
        rabbitMqService.sendAfterCommit(ROUTING_KEY, PAYLOAD);

        verify(rabbitTemplate).convertAndSend(ROUTING_KEY, PAYLOAD);
    }

    @Test
    void sendAfterCommit_shouldSendAfterCommit_whenTransactionIsActive() {
        TransactionSynchronizationManager.initSynchronization();

        rabbitMqService.sendAfterCommit(ROUTING_KEY, PAYLOAD);

        verifyNoInteractions(rabbitTemplate);

        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);

        verify(rabbitTemplate).convertAndSend(ROUTING_KEY, PAYLOAD);
    }

    @Test
    void sendAfterCommit_shouldNotSend_whenTransactionIsRolledBack() {
        TransactionSynchronizationManager.initSynchronization();

        rabbitMqService.sendAfterCommit(ROUTING_KEY, PAYLOAD);
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(synchronization -> synchronization.afterCompletion(
                        TransactionSynchronization.STATUS_ROLLED_BACK));

        verifyNoInteractions(rabbitTemplate);
    }

    @Test
    void sendAfterCommitToExchange_shouldSendImmediately_whenNoTransactionIsActive() {
        rabbitMqService.sendAfterCommit(EXCHANGE, ROUTING_KEY, PAYLOAD);

        verify(rabbitTemplate).convertAndSend(EXCHANGE, ROUTING_KEY, PAYLOAD);
    }

    @Test
    void sendAfterCommitToExchange_shouldSendAfterCommit_whenTransactionIsActive() {
        TransactionSynchronizationManager.initSynchronization();

        rabbitMqService.sendAfterCommit(EXCHANGE, ROUTING_KEY, PAYLOAD);

        verifyNoInteractions(rabbitTemplate);

        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);

        verify(rabbitTemplate).convertAndSend(EXCHANGE, ROUTING_KEY, PAYLOAD);
    }

    @Test
    void sendAfterCommitToExchange_shouldNotSend_whenTransactionIsRolledBack() {
        TransactionSynchronizationManager.initSynchronization();

        rabbitMqService.sendAfterCommit(EXCHANGE, ROUTING_KEY, PAYLOAD);
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(synchronization -> synchronization.afterCompletion(
                        TransactionSynchronization.STATUS_ROLLED_BACK));

        verifyNoInteractions(rabbitTemplate);
    }
}
