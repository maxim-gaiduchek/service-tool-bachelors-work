package ust.servicetool.service.chats.domain.message.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.utils.DateTimeUtils;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.service.ChatService;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageActionType;
import ust.servicetool.service.chats.domain.message.assembler.MessageDtoAssembler;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.dto.NotificationMessageDto;
import ust.servicetool.service.chats.domain.message.mapper.MessageMapper;
import ust.servicetool.service.chats.domain.message.service.MessageProducer;
import ust.servicetool.service.chats.domain.message.service.MessageService;

import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Lazy})
public class MessageProducerImpl implements MessageProducer {

    private static final String MESSAGES_DESTINATION = "/messages";
    private static final String MESSAGES_NOTIFICATIONS_DESTINATION = "/messages/notifications";

    private final SimpMessagingTemplate messagingTemplate;
    private final MessageDtoAssembler messageDtoAssembler;
    private final MessageMapper messageMapper;
    private final MessageService messageService;
    private final ChatService chatService;

    @Transactional
    @Override
    public void sendMessage(UUID messageId) {
        var message = messageService.getByIdOrThrow(messageId);
        sendMessage(message);
    }

    @Override
    @Transactional
    public void sendMessage(UUID messageId, UUID temporaryId) {
        var message = messageService.getByIdOrThrow(messageId);
        sendMessage(message, temporaryId);
    }

    @Override
    @Transactional
    public void sendMessage(Message message) {
        sendMessage(message, message.getId());
    }

    @Override
    @Transactional
    public void sendMessage(Message message, UUID temporaryId) {
        var chat = message.getChat();
        var userId = message.getSender().getUserId();
        var messageDto = messageDtoAssembler.toSendDto(message, userId);
        var notificationMessageDto = messageMapper.toNotificationDto(message, MessageActionType.SEND);
        chat.getMembers()
                .forEach(chatMember -> {
                    var messageDtoBuilder = messageDto.toBuilder();
                    if (chatMember.getUserId().equals(userId)) {
                        messageDtoBuilder.temporaryId(temporaryId).seen(true);
                    } else {
                        messageDtoBuilder.seen(false);
                    }
                    sendMessageToUser(messageDtoBuilder.build(), chatMember.getUserId());
                });
        chat.getMembers().stream()
                .filter(chatMember -> !Objects.equals(chatMember.getUserId(), userId))
                .forEach(chatMember -> sendNotificationToUser(notificationMessageDto, chatMember.getUserId()));
    }

    @Override
    @Transactional
    public void sendMessageSeen(UUID messageId, Long userId) {
        var message = messageService.getByIdOrThrow(messageId);
        sendMessageSeen(message, userId);
    }

    @Override
    @Transactional
    public void sendMessageSeen(Message message, Long seenByUserId) {
        var messageDto = messageDtoAssembler.toSeenDto(message);
        var notificationMessageDto = messageMapper.toNotificationDto(message, MessageActionType.SEEN);
        sendMessageToUser(messageDto, seenByUserId);
        sendMessageToUser(messageDto, message.getSender().getUserId());
        sendNotificationToUser(notificationMessageDto, seenByUserId);
    }

    @Override
    @Transactional
    public void sendMessageEdit(UUID messageId) {
        var message = messageService.getByIdOrThrow(messageId);
        sendMessageEdit(message);
    }

    @Override
    @Transactional
    public void sendMessageEdit(Message message) {
        var chat = message.getChat();
        var messageDto = messageDtoAssembler.toEditDto(message);
        chat.getMembers().forEach(chatMember -> sendMessageToUser(messageDto, chatMember.getUserId()));
    }

    @Override
    @Transactional
    public void sendMessageDelete(UUID messageId, UUID chatId) {
        var chat = chatService.getByIdOrThrow(chatId);
        var messageDto = messageMapper.toDto(messageId, chatId, MessageActionType.DELETE);
        chat.getMembers().forEach(chatMember -> sendMessageToUser(messageDto, chatMember.getUserId()));
        // TODO resolve when notifications will be released
        /*
        var notificationMessageDto = messageMapper.toNotificationDto(messageId, chatId, MessageActionType.DELETE);
        chat.getMembers().stream()
                .filter(chatMember -> !Objects.equals(chatMember.getUserId(), message.getSender().getUserId()))
                .filter(chatMember -> !hasChatMemberSeenMessage(chatMember, message))
                .forEach(chatMember -> sendNotificationToUser(notificationMessageDto, chatMember.getUserId()));*/
    }

    private boolean hasChatMemberSeenMessage(ChatMember chatMember, Message message) {
        return chatMember.getLastSeenMessageAt() != null
               && DateTimeUtils.isBeforeOrEqual(message.getProcessedAt(), chatMember.getLastSeenMessageAt());
    }

    private void sendMessageToUser(MessageDto messageDto, Long userId) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                MESSAGES_DESTINATION,
                messageDto
        );
    }

    private void sendNotificationToUser(NotificationMessageDto messageDto, Long userId) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                MESSAGES_NOTIFICATIONS_DESTINATION,
                messageDto
        );
    }
}
