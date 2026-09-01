package ust.servicetool.common.services.amqp.config;

import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMqConfiguration {

    @Value("${rabbitmq.queues.security.create-credentials}")
    private String securityCreateCredentialsQueueName;
    @Value("${rabbitmq.queues.security.update-credentials}")
    private String securityUpdateCredentialsQueueName;

    @Value("${rabbitmq.queues.chats.update-service-request-closed}")
    private String chatsServiceRequestClosedQueueName;

    @Value("${rabbitmq.queues.notification.send-credentials}")
    private String notificationCredentialsQueueName;
    @Value("${rabbitmq.queues.notification.send-auth-link}")
    private String notificationAuthLinkQueueName;
    @Value("${rabbitmq.queues.notification.send-new-service-request}")
    private String notificationNewServiceRequestQueueName;

    @Value("${rabbitmq.exchanges.minio.minio-events}")
    private String minioEventsExchangeName;

    @Bean
    public Queue securityCreateCredentialsQueue() {
        return new Queue(securityCreateCredentialsQueueName, true);
    }

    @Bean
    public Queue securityUpdateCredentialsQueue() {
        return new Queue(securityUpdateCredentialsQueueName, true);
    }

    @Bean
    public Queue chatsServiceRequestClosedQueue() {
        return new Queue(chatsServiceRequestClosedQueueName, true);
    }

    @Bean
    public Queue notificationCredentialsQueue() {
        return new Queue(notificationCredentialsQueueName, true);
    }

    @Bean
    public Queue notificationAuthLinkQueue() {
        return new Queue(notificationAuthLinkQueueName, true);
    }

    @Bean
    public Queue notificationNewServiceRequestQueue() {
        return new Queue(notificationNewServiceRequestQueueName, true);
    }

    @Bean
    public DirectExchange minioEventsExchange() {
        return new DirectExchange(minioEventsExchangeName, true, false);
    }
}
