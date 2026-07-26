package ust.servicetool.common.services.amqp.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMqConfiguration {

    @Value("${queues.rabbit.security.create-credentials}")
    private String securityCreateCredentialsQueue;
    @Value("${queues.rabbit.security.update-credentials}")
    private String securityUpdateCredentialsQueue;

    @Value("${queues.rabbit.chats.update-service-request-closed}")
    private String chatsServiceRequestClosedQueue;

    @Value("${queues.rabbit.notification.send-credentials}")
    private String notificationCredentialsQueue;
    @Value("${queues.rabbit.notification.send-auth-link}")
    private String notificationAuthLinkQueue;
    @Value("${queues.rabbit.notification.send-new-service-request}")
    private String notificationNewServiceRequestQueue;

    @Bean
    public Queue securityCreateCredentialsQueue() {
        return new Queue(securityCreateCredentialsQueue, true);
    }

    @Bean
    public Queue securityUpdateCredentialsQueue() {
        return new Queue(securityUpdateCredentialsQueue, true);
    }

    @Bean
    public Queue chatsServiceRequestClosedQueue() {
        return new Queue(chatsServiceRequestClosedQueue, true);
    }

    @Bean
    public Queue notificationCredentialsQueue() {
        return new Queue(notificationCredentialsQueue, true);
    }

    @Bean
    public Queue notificationAuthLinkQueue() {
        return new Queue(notificationAuthLinkQueue, true);
    }

    @Bean
    public Queue notificationNewServiceRequestQueue() {
        return new Queue(notificationNewServiceRequestQueue, true);
    }
}
