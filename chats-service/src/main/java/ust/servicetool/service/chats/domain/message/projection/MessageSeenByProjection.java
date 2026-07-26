package ust.servicetool.service.chats.domain.message.projection;

import java.util.UUID;

public interface MessageSeenByProjection {

    UUID getMessageId();

    Long getUserId();
}
