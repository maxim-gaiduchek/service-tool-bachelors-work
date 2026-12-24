package ust.servicetool.common.services.amqp.config;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import ust.servicetool.common.services.amqp.config.properties.RabbitMqRoutingKeys;
import ust.servicetool.common.services.amqp.config.properties.RabbitMqExchanges;
import ust.servicetool.common.services.amqp.config.properties.RabbitMqQueues;

@Configuration
@EnableRabbit
@RequiredArgsConstructor
public class RabbitMqConfiguration {

    private static final Duration DEAD_LETTER_TTL = Duration.ofDays(7);

    private final RabbitMqQueues rabbitMqQueues;
    private final RabbitMqExchanges rabbitMqExchanges;
    private final RabbitMqRoutingKeys rabbitMqRoutingKeys;

    @Bean
    public Queue deadLettersQueue() {
        return QueueBuilder.durable(rabbitMqQueues.deadLetters())
                .ttl((int) DEAD_LETTER_TTL.toMillis())
                .build();
    }

    @Bean
    public Queue securityCreateCredentialsQueue() {
        return new Queue(rabbitMqQueues.security().createCredentials(), true);
    }

    @Bean
    public Queue securityUpdateCredentialsQueue() {
        return new Queue(rabbitMqQueues.security().updateCredentials(), true);
    }

    @Bean
    public Queue chatsUpdateServiceRequestClosedQueue() {
        return new Queue(rabbitMqQueues.chats().updateServiceRequestClosed(), true);
    }

    @Bean
    public Queue notificationSendCredentialsQueue() {
        return new Queue(rabbitMqQueues.notification().sendCredentials(), true);
    }

    @Bean
    public Queue notificationSendAuthLinkQueue() {
        return new Queue(rabbitMqQueues.notification().sendRegistrationLink(), true);
    }

    @Bean
    public Queue notificationSendPasswordRecoveryQueue() {
        return new Queue(rabbitMqQueues.notification().sendPasswordRecovery(), true);
    }

    @Bean
    public Queue notificationNewServiceRequestQueue() {
        return new Queue(rabbitMqQueues.notification().sendNewServiceRequest(), true);
    }

    @Bean
    public TopicExchange userEventsExchange() {
        return new TopicExchange(rabbitMqExchanges.user().events(), true, false);
    }

    @Bean
    public Queue securityUserUpdateEventQueue() {
        return new Queue(rabbitMqQueues.security().userUpdateEvent(), true);
    }

    @Bean
    public Binding securityUserUpdateEventBinding(TopicExchange userEventsExchange,
                                                  Queue securityUserUpdateEventQueue) {
        return BindingBuilder
                .bind(securityUserUpdateEventQueue)
                .to(userEventsExchange)
                .with(rabbitMqRoutingKeys.user().updateEvents());
    }

    @Bean
    public Queue chatsUserUpdateEventQueue() {
        return new Queue(rabbitMqQueues.chats().userUpdateEvent(), true);
    }

    @Bean
    public Binding chatsUserUpdateEventBinding(TopicExchange userEventsExchange,
                                               Queue chatsUserUpdateEventQueue) {
        return BindingBuilder
                .bind(chatsUserUpdateEventQueue)
                .to(userEventsExchange)
                .with(rabbitMqRoutingKeys.user().updateEvents());
    }

    @Bean
    public TopicExchange userAuthEventsExchange() {
        return new TopicExchange(rabbitMqExchanges.userAuth().events(), true, false);
    }

    @Bean
    public Queue rootUserAuthUpdateEventQueue() {
        return new Queue(rabbitMqQueues.root().userAuthUpdateEvent(), true);
    }

    @Bean
    public Binding rootUserAuthUpdateEventBinding(TopicExchange userAuthEventsExchange,
                                                  Queue rootUserAuthUpdateEventQueue) {
        return BindingBuilder
                .bind(rootUserAuthUpdateEventQueue)
                .to(userAuthEventsExchange)
                .with(rabbitMqRoutingKeys.userAuth().updateEvents());
    }
}
