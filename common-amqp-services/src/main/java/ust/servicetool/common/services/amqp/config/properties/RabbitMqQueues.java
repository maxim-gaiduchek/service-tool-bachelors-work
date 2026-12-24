package ust.servicetool.common.services.amqp.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rabbitmq.queues")
public record RabbitMqQueues(
        Root root,
        Security security,
        Chats chats,
        Notification notification,
        String deadLetters
) {

    public record Root(
            String userAuthUpdateEvent
    ) {
    }

    public record Security(
            String createCredentials,
            String updateCredentials,
            String userUpdateEvent
    ) {
    }

    public record Chats(
            String updateServiceRequestClosed,
            String userUpdateEvent
    ) {
    }

    public record Notification(
            String sendCredentials,
            String sendRegistrationLink,
            String sendPasswordRecovery,
            String sendNewServiceRequest
    ) {
    }
}
