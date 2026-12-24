package ust.servicetool.service.chats.controller.message;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.security.utils.AccessUtils;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.service.chats.domain.chat.service.ChatProducer;
import ust.servicetool.service.chats.domain.document.dto.CompleteMessageDocumentUploadDto;
import ust.servicetool.service.chats.domain.message.assembler.MessageDtoAssembler;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.service.MessageProducer;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.domain.message.validation.group.TemporaryIdRequired;
import ust.servicetool.service.chats.service.ChatsAccessService;

import java.util.UUID;

@RestController
@RequestMapping("/chats/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final MessageProducer messageProducer;
    private final ChatsAccessService accessService;
    private final SecurityProvider securityProvider;
    private final ChatProducer chatProducer;
    private final MessageDtoAssembler messageDtoAssembler;

    @PostMapping
    @PreAuthorize("@accessService.hasAccessToChat(#messageDto.chat.id)")
    public MessageDto sendMessage(@RequestBody @Validated(CreateGroup.class) MessageDto messageDto) {
        var message = messageService.save(messageDto);
        if (message.getProcessed()) {
            messageProducer.sendMessage(message, messageDto.getTemporaryId());
            chatProducer.sendUpdate(message.getChat());
        }
        return messageDtoAssembler.messageDtoAssembler(message)
                .withDocumentsAndUploadUrls()
                .withSeen()
                .withSeenBy()
                .withSender()
                .assemble();
    }

    @PostMapping("/{id}/documents")
    public MessageDto uploadMessageDocument(@PathVariable UUID id,
                                            @RequestPart("dto") @Validated(TemporaryIdRequired.class) MessageDto messageDto,
                                            @RequestPart("file") MultipartFile file) {
        var messageToUpload = messageService.getByIdOrThrow(id);
        AccessUtils.allValidOrThrow(
                () -> accessService.isAuthenticatedUserId(messageToUpload.getSender().getUserId()),
                () -> accessService.hasAccessToChat(messageToUpload.getChat())
        );
        var message = messageService.uploadDocument(id, file);
        if (message.getProcessed()) {
            messageProducer.sendMessage(message, messageDto.getTemporaryId());
            chatProducer.sendUpdate(message.getChat());
        }
        return messageDtoAssembler.toDto(message);
    }

    @PostMapping("/{messageId}/documents/{documentId}/complete")
    public void completeMessageDocumentUpload(@PathVariable UUID messageId, @PathVariable Long documentId,
                                              @RequestBody @Valid CompleteMessageDocumentUploadDto uploadDto) {
        var message = messageService.getByIdOrThrow(messageId);
        AccessUtils.allValidOrThrow(
                () -> accessService.isAuthenticatedUserId(message.getSender().getUserId()),
                () -> accessService.hasAccessToChat(message.getChat())
        );
        messageService.completeDocumentUpload(messageId, documentId, uploadDto.getParts());
    }

    @PutMapping("/seen")
    @PreAuthorize("@accessService.hasAccessToChat(#messageDto.chat.id)")
    public MessageDto seenMessage(@RequestBody @Validated(IdRequiredGroup.class) MessageDto messageDto) {
        var seenByUserId = securityProvider.fetchUserId();
        var updatedMessage = messageService.updateSeenBy(messageDto, seenByUserId);
        messageProducer.sendMessageSeen(updatedMessage, seenByUserId);
        chatProducer.sendUpdate(updatedMessage.getChat(), seenByUserId);
        return messageDtoAssembler.toDto(updatedMessage);
    }

    @PutMapping
    public MessageDto editMessage(@RequestBody @Validated(IdRequiredGroup.class) MessageDto messageDto) {
        var message = messageService.getByIdOrThrow(messageDto.getId());
        AccessUtils.allValidOrThrow(
                () -> accessService.isAuthenticatedUserId(message.getSender().getUserId()),
                () -> accessService.hasAccessToChat(message.getChat())
        );
        var editedMessage = messageService.edit(messageDto);
        messageProducer.sendMessageEdit(editedMessage);
        chatProducer.sendUpdate(editedMessage.getChat());
        return messageDtoAssembler.toDto(editedMessage);
    }

    @DeleteMapping("/{messageId}")
    public void deleteMessage(@PathVariable UUID messageId) {
        var message = messageService.getByIdOrThrow(messageId);
        AccessUtils.allValidOrThrow(
                () -> accessService.isAuthenticatedUserId(message.getSender().getUserId()),
                () -> accessService.hasAccessToChat(message.getChat())
        );
        var chatId = message.getChat().getId();
        messageService.delete(messageId);
        messageProducer.sendMessageDelete(messageId, chatId);
        chatProducer.sendUpdate(message.getChat());
    }
}
