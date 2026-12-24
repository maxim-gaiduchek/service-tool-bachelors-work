package ust.servicetool.common.services.amqp.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rabbitmq.exchanges")
public record RabbitMqExchanges(
        User user,
        UserAuth userAuth
) {

    public record User(
            String events
    ) {
    }

    public record UserAuth(
            String events
    ) {
    }
}
