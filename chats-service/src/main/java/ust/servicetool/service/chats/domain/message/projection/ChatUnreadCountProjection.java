package ust.servicetool.service.chats.domain.message.projection;

import java.util.UUID;

public interface ChatUnreadCountProjection {

    UUID getChatId();

    Long getUnreadCount();
}
