package ust.servicetool.service.chats.domain.message.projection;

public interface ChatMemberUnreadCountProjection {

    Long getUserId();

    Long getUnreadCount();
}
