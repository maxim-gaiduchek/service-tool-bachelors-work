package ust.servicetool.service.chats.domain.chat.service;

import ust.servicetool.service.chats.domain.chat.ChatMember;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatMemberService {

    Optional<ChatMember> findById(Long id);

    ChatMember getByIdOrThrow(Long id);

    List<ChatMember> findAllByIds(Collection<Long> ids);

    List<ChatMember> findAllByChatIds(Collection<UUID> chatIds);

    ChatMember save(ChatMember chatMember);

    void setLastSeenMessageToPreviousMessage(UUID chatId, UUID messageId);
}
