package ust.servicetool.common.services.amqp.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rabbitmq.routing-keys")
public record RabbitMqRoutingKeys(
        User user,
        UserAuth userAuth
) {

    public record User(
            String updateEvents
    ) {
    }

    public record UserAuth(
            String updateEvents
    ) {
    }
}
