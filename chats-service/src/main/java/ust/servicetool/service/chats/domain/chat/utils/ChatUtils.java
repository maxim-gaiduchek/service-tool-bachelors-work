package ust.servicetool.service.chats.domain.chat.utils;

import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.ChatType;
import lombok.experimental.UtilityClass;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@UtilityClass
public class ChatUtils {

    public Optional<ChatMember> fetchChatMemberOptional(Chat chat, Long userId) {
        return Optional.ofNullable(chat)
                .map(Chat::getMembers)
                .map(CollectionUtils::emptyIfNull)
                .flatMap(members -> members.stream()
                        .filter(chatMember -> chatMember.getUserId().equals(userId))
                        .findAny());
    }

    public ChatMember fetchChatMember(Chat chat, Long userId) {
        return fetchChatMemberOptional(chat, userId)
                .orElse(null);
    }

    /*public ChatMember fetchOtherChatMember(Chat chat, Long userId) {
        if (ChatType.GROUP.equals(chat.getType())) {
            return null;
        }
        return CollectionUtils.emptyIfNull(chat.getMembers()).stream()
                .filter(chatMember -> !chatMember.getUserId().equals(userId))
                .findAny()
                .orElse(null);
    }*/

    public List<Chat> fetchChatsByType(List<Chat> chats, ChatType chatType) {
        return CollectionUtils.emptyIfNull(chats).stream()
                .filter(chat -> Objects.equals(chat.getType(), chatType))
                .toList();
    }

    /*public List<ChatMember> fetchAllActiveChatMembers(Chat chat) {
        if (chat == null) {
            return null;
        }
        return chat.getMembers().stream()
                .filter(member -> ChatMemberStatus.ACTIVE.equals(member.getStatus()))
                .toList();
    }*/
}
