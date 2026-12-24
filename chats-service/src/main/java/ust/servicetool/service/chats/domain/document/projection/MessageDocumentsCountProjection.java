package ust.servicetool.service.chats.domain.document.projection;

import java.util.UUID;

public interface MessageDocumentsCountProjection {

    UUID getMessageId();

    Long getDocumentsCount();
}
