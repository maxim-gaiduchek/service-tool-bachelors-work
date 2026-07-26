package ust.servicetool.service.chats.domain.chat.service;

import ust.servicetool.service.chats.domain.chat.ChatMember;

import java.util.Optional;
import java.util.UUID;

public interface ChatMemberService {

    Optional<ChatMember> findById(Long id);

    ChatMember getByIdOrThrow(Long id);

    ChatMember save(ChatMember chatMember);

    void setLastReadMessageToPreLastRead(UUID chatId, UUID messageId);
}
