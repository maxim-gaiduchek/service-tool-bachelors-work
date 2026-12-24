package ust.servicetool.service.chats.domain.message.datafactory;

import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageType;

import java.time.ZonedDateTime;

public final class MessageTestData {

    private MessageTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Message createTestMessage(Chat chat, ChatMember sender, String content, ZonedDateTime processedAt) {
        return Message.builder()
                .chat(chat)
                .sender(sender)
                .type(MessageType.TEXT)
                .content(content)
                .processedAt(processedAt)
                .processed(true)
                .deleted(false)
                .build();
    }
}
