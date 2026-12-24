package ust.servicetool.service.chats.domain.chat.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.assembler.ChatDtoAssembler;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.service.ChatProducer;
import ust.servicetool.service.chats.domain.chat.service.ChatService;
import ust.servicetool.service.chats.domain.message.service.MessageService;

import java.util.UUID;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Lazy})
public class ChatProducerImpl implements ChatProducer {

    private static final String CHATS_DESTINATION = "/chats";

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatDtoAssembler chatDtoAssembler;
    private final MessageService messageService;
    private final ChatService chatService;

    @Override
    @Transactional
    public void sendUpdate(UUID chatId) {
        var chat = chatService.getByIdOrThrow(chatId);
        sendUpdate(chat);
    }

    @Override
    @Transactional
    public void sendUpdateByMessageId(UUID messageId) {
        var message = messageService.getByIdOrThrow(messageId);
        var chat = message.getChat();
        sendUpdate(chat);
    }

    @Override
    @Transactional
    public void sendUpdate(Chat chat) {
        chatDtoAssembler.toDtosByMembers(chat)
                .forEach((userId, chatDto) -> sendMessageToUser(chatDto, userId));
    }

    @Override
    @Transactional
    public void sendUpdate(UUID chatId, Long userId) {
        var chat = chatService.getByIdOrThrow(chatId);
        sendUpdate(chat, userId);
    }

    @Override
    @Transactional
    public void sendUpdateByMessageId(UUID messageId, Long userId) {
        var message = messageService.getByIdOrThrow(messageId);
        var chat = message.getChat();
        sendUpdate(chat, userId);
    }

    @Override
    @Transactional
    public void sendUpdate(Chat chat, Long userId) {
        var chatDto = chatDtoAssembler.toDto(chat, userId);
        sendMessageToUser(chatDto, userId);
    }

    private void sendMessageToUser(ChatDto chatDto, Long userId) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                CHATS_DESTINATION,
                chatDto
        );
    }
}
