package ust.servicetool.service.chats.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import ust.servicetool.common.services.document.domain.event.minio.dto.MinioEventDto;
import ust.servicetool.service.chats.service.MinioEventHandler;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "rabbitmq.queues.documents.minio.events")
public class MinioRabbitMqListener {

    private final MinioEventHandler minioEventHandler;

    @RabbitListener(queues = "${rabbitmq.queues.documents.minio.events}")
    public void handleMinioEvent(MinioEventDto minioEventDto) {
        log.info("Received MinIO event notification: minioEventDto={}", minioEventDto);
        minioEventHandler.handle(minioEventDto);
    }
}
