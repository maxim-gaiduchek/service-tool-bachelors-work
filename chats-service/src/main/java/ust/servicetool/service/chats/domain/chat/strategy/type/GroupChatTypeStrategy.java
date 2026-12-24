package ust.servicetool.service.chats.domain.chat.strategy.type;

import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatExceptionCode;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class GroupChatTypeStrategy implements ChatTypeStrategy {

    private final ChatMembersFactory chatMembersFactory;

    @Override
    public ChatType getType() {
        return ChatType.GROUP;
    }

    @Override
    public Chat create(ChatDto chatDto, Long creatorUserId) {
        var title = fetchTitle(chatDto);
        var otherUserIds = chatMembersFactory.fetchUserIds(chatDto.getMembers());
        otherUserIds.remove(creatorUserId);
        if (otherUserIds.isEmpty()) {
            throw new ValidationException(ChatExceptionCode.GROUP_CHAT_MEMBERS_ARE_EMPTY);
        }
        chatMembersFactory.checkUsersExist(otherUserIds);
        var chat = Chat.builder()
                .type(getType())
                .title(title)
                .closed(false)
                .build();
        chatMembersFactory.setMembers(chat, Stream.concat(Stream.of(creatorUserId), otherUserIds.stream()).toList());
        return chat;
    }

    @Override
    public void update(Chat chat, ChatDto chatDto) {
        chatMembersFactory.checkMembersAreNotSet(chatDto, getType());
        if (chatDto.getTitle() != null) {
            chat.setTitle(fetchTitle(chatDto));
        }
    }

    private String fetchTitle(ChatDto chatDto) {
        var title = StringUtils.trimToNull(chatDto.getTitle());
        if (title == null) {
            throw new ValidationException(ChatExceptionCode.GROUP_CHAT_TITLE_IS_EMPTY);
        }
        return title;
    }
}
