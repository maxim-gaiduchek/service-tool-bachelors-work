package ust.servicetool.service.chats.domain.chat.service.impl;

import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.assembler.ChatDtoAssembler;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.service.ChatProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatProducerImpl implements ChatProducer {

    private static final String CHATS_DESTINATION = "/chats";

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatDtoAssembler chatDtoAssembler;

    @Override
    public void sendUpdate(Chat chat) {
        var chatDto = chatDtoAssembler.toDto(chat);
        chat.getMembers().forEach(chatMember -> sendMessageToUser(chatDto, chatMember.getUserId()));
    }

    @Override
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
