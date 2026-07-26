package ust.servicetool.service.chats.controller.message;

import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.security.utils.AccessUtils;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.service.chats.domain.chat.service.ChatProducer;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.service.MessageProducer;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.service.ChatsAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class MessageWebSocketController {

    private final MessageService messageService;
    private final MessageProducer messageProducer;
    private final ChatProducer chatProducer;
    private final SecurityProvider securityProvider;
    private final ChatsAccessService accessService;

    @MessageMapping("/chats/message.send")
    public void sendMessage(@Payload @Validated(CreateGroup.class) MessageDto messageDto,
                            Principal principal) {
        AccessUtils.allValidOrThrow(
                () -> accessService.hasAccessToChat(messageDto.getChat().getId(), principal)
        );
        var userId = securityProvider.fetchUserId(principal);
        var message = messageService.save(messageDto, userId);
        messageProducer.sendMessage(message, messageDto.getTemporaryId());
        chatProducer.sendUpdate(message.getChat());
    }

    @MessageMapping("/chats/message.seen")
    public void seenMessage(@Payload @Validated(IdRequiredGroup.class) MessageDto messageDto,
                            Principal principal) {
        var message = messageService.getByIdOrThrow(messageDto.getId());
        AccessUtils.allValidOrThrow(
                () -> accessService.hasAccessToChat(message.getChat().getId(), principal)
        );
        var seenByUserId = securityProvider.fetchUserId(principal);
        var updatedMessage = messageService.updateSeenBy(messageDto, seenByUserId);
        messageProducer.sendMessageSeen(updatedMessage, seenByUserId);
        chatProducer.sendUpdate(updatedMessage.getChat(), seenByUserId);
    }

    @MessageMapping("/chats/message.edit")
    public void editMessage(@Payload @Validated(IdRequiredGroup.class) MessageDto messageDto,
                            Principal principal) {
        AccessUtils.allValidOrThrow(
                () -> accessService.isAuthenticatedUserIdByMessage(messageDto.getId(), principal),
                () -> accessService.hasAccessToChatByMessage(messageDto.getId(), principal)
        );
        var editedMessage = messageService.edit(messageDto);
        var chat = editedMessage.getChat();
        messageProducer.sendMessageEdit(editedMessage, chat);
        chatProducer.sendUpdate(chat);
    }

    @MessageMapping("/chats/message.delete")
    public void deleteMessage(@Payload @Validated(IdRequiredGroup.class) MessageDto messageDto,
                              Principal principal) {
        AccessUtils.allValidOrThrow(
                () -> accessService.isAuthenticatedUserIdByMessage(messageDto.getId(), principal),
                () -> accessService.hasAccessToChatByMessage(messageDto.getId(), principal)
        );
        var message = messageService.getByIdOrThrow(messageDto.getId());
        var chat = message.getChat();
        messageService.delete(messageDto);
        messageProducer.sendMessageDelete(message, chat);
        chatProducer.sendUpdate(chat);
    }
}
