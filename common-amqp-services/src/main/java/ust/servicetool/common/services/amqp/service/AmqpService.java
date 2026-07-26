package ust.servicetool.common.services.amqp.service;

public interface AmqpService {

    void register(String queueName, Object obj);
}
