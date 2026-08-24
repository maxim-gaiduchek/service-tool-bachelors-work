package ust.servicetool.common.services.document.config;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioRabbitMqConfiguration {

    @Bean
    @ConditionalOnProperty(name = "queues.rabbit.documents.minio.events")
    public Queue documentsMinioEventsQueue(@Value("${queues.rabbit.documents.minio.events}") String queueName) {
        return new Queue(queueName, true);
    }
}
