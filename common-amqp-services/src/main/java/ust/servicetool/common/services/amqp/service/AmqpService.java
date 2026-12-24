package ust.servicetool.common.services.amqp.service;

public interface AmqpService {

    void send(String routingKey, Object obj);

    void send(String exchange, String routingKey, Object obj);

    void sendAfterCommit(String routingKey, Object obj);

    void sendAfterCommit(String exchange, String routingKey, Object obj);
}
