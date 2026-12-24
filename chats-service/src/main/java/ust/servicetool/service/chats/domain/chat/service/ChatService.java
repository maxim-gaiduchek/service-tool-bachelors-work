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

    Chat joinServiceRequestChat(Long serviceRequestId, Long userId);

    List<Chat> findAllByUserId(Long userId);

    Chat save(Chat chat);

    Chat create(ChatDto chatDto);

    Chat update(UUID id, ChatDto chatDto);

    void checkChatIsOpen(Chat chat);

    void setLastMessageToPreviousMessage(UUID chatId, UUID messageId);

    void updateServiceRequestChatClosed(Long serviceRequestId, boolean closed);

    void processUserDeleted(Long userId);
}
