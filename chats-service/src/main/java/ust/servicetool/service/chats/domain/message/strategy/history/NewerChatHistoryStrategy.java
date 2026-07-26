package ust.servicetool.service.chats.domain.message.strategy.history;

import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NewerChatHistoryStrategy implements ChatHistoryStrategy {

    private final MessageRepository messageRepository;

    @Override
    public List<Message> getHistory(Chat chat, ZonedDateTime offset, Long userId) {
        return messageRepository.findAllNewerMessages(chat.getId(), offset, userId, MESSAGES_TO_LOAD);
    }
}
