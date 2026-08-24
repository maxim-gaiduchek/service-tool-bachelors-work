package ust.servicetool.service.chats.service;

import ust.servicetool.common.services.document.domain.event.minio.dto.MinioEventDto;

public interface MinioEventHandler {

    void handle(MinioEventDto minioEventDto);
}
