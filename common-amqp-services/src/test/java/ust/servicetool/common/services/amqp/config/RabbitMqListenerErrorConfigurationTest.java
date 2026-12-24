package ust.servicetool.common.services.amqp.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.support.ListenerExecutionFailedException;
import org.springframework.boot.retry.RetryPolicySettings;
import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryTemplate;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.code.DefaultExceptionCode;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RabbitMqListenerErrorConfigurationTest {

    private static final long MAX_RETRIES = 2;
    private static final String ORIGINAL_QUEUE = "notification.send-credentials";
    private static final String DEAD_LETTERS_QUEUE = "dead-letters";

    private RabbitMqListenerErrorConfiguration configuration;
    private RetryTemplate retryTemplate;

    @BeforeEach
    void setUp() {
        configuration = new RabbitMqListenerErrorConfiguration();
        var settings = new RetryPolicySettings();
        settings.setMaxRetries(MAX_RETRIES);
        settings.setDelay(Duration.ZERO);
        configuration.rabbitListenerRetrySettingsCustomizer().customize(settings);
        retryTemplate = new RetryTemplate(settings.createRetryPolicy());
    }

    @Test
    void retryPolicy_shouldNotRetry_whenListenerThrowsAbstractException() {
        var attempts = new AtomicInteger();

        assertThatThrownBy(() -> retryTemplate.execute(() -> {
            attempts.incrementAndGet();
            throw new ListenerExecutionFailedException("Listener failed",
                    new EntityNotFoundException(DefaultExceptionCode.UNHANDLED_ERROR));
        })).isInstanceOf(RetryException.class)
                .hasCauseInstanceOf(ListenerExecutionFailedException.class);

        assertThat(attempts).hasValue(1);
    }

    @Test
    void retryPolicy_shouldRetryUpToMaxRetries_whenListenerThrowsUnexpectedException() {
        var attempts = new AtomicInteger();

        assertThatThrownBy(() -> retryTemplate.execute(() -> {
            attempts.incrementAndGet();
            throw new ListenerExecutionFailedException("Listener failed", new IllegalStateException("Unexpected"));
        })).isInstanceOf(RetryException.class)
                .hasCauseInstanceOf(ListenerExecutionFailedException.class);

        assertThat(attempts).hasValue((int) MAX_RETRIES + 1);
    }

    @Test
    void messageRecoverer_shouldMoveMessageToDeadLettersQueue_withOriginalQueueAndErrorCode() {
        var messageProperties = new MessageProperties();
        messageProperties.setConsumerQueue(ORIGINAL_QUEUE);
        var message = new Message(new byte[0], messageProperties);
        var amqpTemplate = mock(AmqpTemplate.class);
        var recoverer = configuration.rabbitListenerMessageRecoverer(amqpTemplate, DEAD_LETTERS_QUEUE);

        recoverer.recover(message, new ListenerExecutionFailedException("Listener failed",
                new EntityNotFoundException(DefaultExceptionCode.UNHANDLED_ERROR)));

        var captor = ArgumentCaptor.forClass(Message.class);
        verify(amqpTemplate).send(eq(""), eq(DEAD_LETTERS_QUEUE), captor.capture());
        var headers = captor.getValue().getMessageProperties().getHeaders();
        assertThat(headers)
                .containsEntry(RabbitMqListenerErrorConfiguration.ORIGINAL_QUEUE_HEADER, ORIGINAL_QUEUE)
                .containsEntry(RabbitMqListenerErrorConfiguration.ERROR_CODE_HEADER,
                        DefaultExceptionCode.UNHANDLED_ERROR.getCode());
    }
}
