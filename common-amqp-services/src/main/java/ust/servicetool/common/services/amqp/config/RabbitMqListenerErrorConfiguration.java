package ust.servicetool.common.services.amqp.config;

import ust.servicetool.common.services.exception.AbstractException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.rabbitmq.autoconfigure.RabbitListenerRetrySettingsCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Configuration
public class RabbitMqListenerErrorConfiguration {

    public static final String ORIGINAL_QUEUE_HEADER = "x-original-queue";
    public static final String ERROR_CODE_HEADER = "x-error-code";
    private static final String DEFAULT_EXCHANGE = "";

    @Bean
    public RabbitListenerRetrySettingsCustomizer rabbitListenerRetrySettingsCustomizer() {
        return settings -> settings.setExceptionPredicate(RabbitMqListenerErrorConfiguration::isRetryable);
    }

    @Bean
    public MessageRecoverer rabbitListenerMessageRecoverer(
            AmqpTemplate amqpTemplate,
            @Value("${rabbitmq.queues.dead-letters}") String deadLettersQueue) {
        return new RepublishMessageRecoverer(amqpTemplate, DEFAULT_EXCHANGE, deadLettersQueue) {
            @Override
            public void recover(Message message, Throwable cause) {
                log.error("Message from queue {} moved to {} after failed processing: {}",
                        message.getMessageProperties().getConsumerQueue(), deadLettersQueue, fetchErrorCode(cause),
                        cause);
                super.recover(message, cause);
            }

            @Override
            protected Map<? extends String, ?> additionalHeaders(Message message, Throwable cause) {
                return Map.of(ORIGINAL_QUEUE_HEADER,
                        Objects.toString(message.getMessageProperties().getConsumerQueue(), ""),
                        ERROR_CODE_HEADER, Objects.toString(fetchErrorCode(cause), ""));
            }
        };
    }

    private static boolean isRetryable(Throwable throwable) {
        return ExceptionUtils.indexOfType(throwable, AbstractException.class) < 0
               && ExceptionUtils.indexOfType(throwable, AmqpRejectAndDontRequeueException.class) < 0;
    }

    private static String fetchErrorCode(Throwable cause) {
        var throwable = cause;
        while (throwable != null) {
            if (throwable instanceof AbstractException abstractException) {
                return abstractException.getExceptionCode().getCode();
            }
            throwable = throwable.getCause();
        }
        return Optional.ofNullable(cause).map(Throwable::getClass).map(Class::getSimpleName).orElse(null);
    }
}
