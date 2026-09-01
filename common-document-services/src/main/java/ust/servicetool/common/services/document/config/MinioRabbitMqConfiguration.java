package ust.servicetool.common.services.document.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioRabbitMqConfiguration {

    @Value("${rabbitmq.routing-keys.minio.minio-events}")
    private String minioEventsRoutingKeyName;

    @Bean
    @ConditionalOnProperty(name = "rabbitmq.queues.documents.minio.events")
    public Queue documentsMinioEventsQueue(@Value("${rabbitmq.queues.documents.minio.events}") String queueName) {
        return new Queue(queueName, true);
    }

    @Bean
    @ConditionalOnProperty(name = "rabbitmq.queues.documents.minio.events")
    public Binding documentsMinioEventsBinding(Queue documentsMinioEventsQueue, DirectExchange minioEventsExchange) {
        return BindingBuilder
                .bind(documentsMinioEventsQueue)
                .to(minioEventsExchange)
                .with(minioEventsRoutingKeyName);
    }
}
