package ust.servicetool.service.root.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.mapper.ServiceRequestMapper;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.service.NotificationService;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    @Value("${rabbitmq.queues.notification.send-new-service-request}")
    private String newServiceRequestQueue;

    private final AmqpService amqpService;
    private final ServiceRequestMapper serviceRequestMapper;

    @Override
    public void sendNewServiceRequest(ServiceRequest serviceRequest, List<Worker> recipients) {
        recipients.stream()
                .filter(worker -> Boolean.TRUE.equals(worker.getAuthEnabled()))
                .map(Worker::getEmail)
                .filter(Objects::nonNull)
                .distinct()
                .map(email -> serviceRequestMapper.toNewServiceRequestEmailRequestDto(serviceRequest, email))
                .forEach(requestDto -> amqpService.sendAfterCommit(newServiceRequestQueue, requestDto));
    }
}
