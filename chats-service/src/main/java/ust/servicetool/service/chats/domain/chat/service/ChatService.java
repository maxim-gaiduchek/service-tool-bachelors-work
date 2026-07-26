package ust.servicetool.service.chats.domain.chat.service;

import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatService {

    Optional<Chat> findById(UUID id);

    Chat getByIdOrThrow(UUID id);

    Optional<Chat> findByServiceRequestId(Long serviceRequestId);

    Chat getByServiceRequestIdOrThrow(Long serviceRequestId);

    List<Chat> findAllByUserId(Long userId);

    Chat save(Chat chat);

    Chat createGroup(ChatDto chatDto);

    Chat createByServiceRequest(ChatDto chatDto);

    void setLastReadMessageToPreLastRead(UUID chatId, UUID messageId);

    void updateServiceRequestChatClosed(Long serviceRequestId, boolean closed);
}
