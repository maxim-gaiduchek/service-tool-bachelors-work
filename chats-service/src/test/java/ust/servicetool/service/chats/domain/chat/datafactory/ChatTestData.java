package ust.servicetool.service.chats.domain.chat.datafactory;

import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.ChatType;

import java.util.Arrays;

public final class ChatTestData {

    private ChatTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Chat createTestChat(ChatType type, String title, Long serviceRequestId, boolean closed,
                                      Long... memberUserIds) {
        var chat = Chat.builder()
                .type(type)
                .title(title)
                .serviceRequestId(serviceRequestId)
                .closed(closed)
                .build();
        Arrays.stream(memberUserIds)
                .map(userId -> createTestChatMember(chat, userId))
                .forEach(chat.getMembers()::add);
        return chat;
    }

    public static ChatMember createTestChatMember(Chat chat, Long userId) {
        return ChatMember.builder()
                .chat(chat)
                .userId(userId)
                .build();
    }
}
