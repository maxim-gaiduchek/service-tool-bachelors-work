package ust.servicetool.service.chats.domain.chat.strategy.type;

import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatExceptionCode;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonalChatTypeStrategy implements ChatTypeStrategy {

    private final ChatMembersFactory chatMembersFactory;
    private final ChatRepository chatRepository;

    @Override
    public ChatType getType() {
        return ChatType.PERSONAL;
    }

    @Override
    public Chat create(ChatDto chatDto, Long creatorUserId) {
        chatMembersFactory.checkTitleIsNotSet(chatDto, getType());
        var otherUserId = fetchOtherUserId(chatDto, creatorUserId);
        return chatRepository.findPersonalChat(ChatType.PERSONAL, creatorUserId, otherUserId)
                .orElseGet(() -> buildChat(creatorUserId, otherUserId));
    }

    @Override
    public void update(Chat chat, ChatDto chatDto) {
        chatMembersFactory.checkTitleIsNotSet(chatDto, getType());
        chatMembersFactory.checkMembersAreNotSet(chatDto, getType());
    }

    private Long fetchOtherUserId(ChatDto chatDto, Long creatorUserId) {
        var otherUserIds = chatMembersFactory.fetchUserIds(chatDto.getMembers());
        otherUserIds.remove(creatorUserId);
        if (otherUserIds.size() != 1) {
            throw new ValidationException(ChatExceptionCode.PERSONAL_CHAT_MEMBERS_ARE_INVALID);
        }
        chatMembersFactory.checkUsersExist(otherUserIds);
        return otherUserIds.iterator().next();
    }

    private Chat buildChat(Long creatorUserId, Long otherUserId) {
        var chat = Chat.builder()
                .type(getType())
                .closed(false)
                .build();
        chatMembersFactory.setMembers(chat, List.of(creatorUserId, otherUserId));
        return chat;
    }
}
