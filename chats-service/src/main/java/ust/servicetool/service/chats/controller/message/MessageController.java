package ust.servicetool.service.chats.controller.message;

import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.security.utils.AccessUtils;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.service.chats.domain.chat.service.ChatProducer;
import ust.servicetool.service.chats.domain.message.assembler.MessageDtoAssembler;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.service.MessageProducer;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.service.ChatsAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    // private final MessageDocumentService messageDocumentService;

    @PostMapping
    @PreAuthorize("@accessService.hasAccessToChat(#messageDto.chat.id)")
    public MessageDto sendMessage(@RequestBody @Validated(CreateGroup.class) MessageDto messageDto) {
        var message = messageService.save(messageDto);
        if (message.getProcessed()) {
            messageProducer.sendMessage(message, messageDto.getTemporaryId());
            chatProducer.sendUpdate(message.getChat());
        }
        return messageDtoAssembler.toDto(message);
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
        var chat = editedMessage.getChat();
        messageProducer.sendMessageEdit(editedMessage, chat);
        chatProducer.sendUpdate(chat);
        return messageDtoAssembler.toDto(editedMessage);
    }

    @DeleteMapping("/{messageId}")
    public void deleteMessage(@PathVariable UUID messageId) {
        var message = messageService.getByIdOrThrow(messageId);
        AccessUtils.allValidOrThrow(
                () -> accessService.isAuthenticatedUserId(message.getSender().getUserId()),
                () -> accessService.hasAccessToChat(message.getChat())
        );
        var chat = message.getChat();
        messageService.delete(messageId);
        messageProducer.sendMessageDelete(message, chat);
        chatProducer.sendUpdate(chat);
    }

    /*@DeleteMapping("/{messageId}/documents/{documentId}/cancel")
    public void cancelFileUploading(@PathVariable UUID messageId, @PathVariable UUID documentId) {
        messageDocumentService.cancelUploading(messageId, documentId);
    }*/

    /*@GetMapping("/photos/{messageDocumentId}")
    public ResponseEntity<?> getPhotoDownloadLinks(@PathVariable UUID messageDocumentId) {
        var messageDocument = messageDocumentService.getPhotoByIdOrThrow(messageDocumentId);
        var message = messageDocument.getMessage();
        var chat = message.getChat();
        AccessUtil.allVariants(
                accessService.checkAuthorizedUserPresenceInChat(chat)
        );
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(storageService.getDownloadSignedUrl(messageDocument.getDocument().getGcsLink())))
                .build();
    }

    @GetMapping("/files/{messageDocumentId}")
    public ResponseEntity<?> getFileDownloadLinks(@PathVariable UUID messageDocumentId) {
        var messageDocument = messageDocumentService.getFileByIdOrThrow(messageDocumentId);
        var message = messageDocument.getMessage();
        var chat = message.getChat();
        AccessUtil.allVariants(
                accessService.checkAuthorizedUserPresenceInChat(chat)
        );
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(storageService.getDownloadSignedUrl(messageDocument.getDocument().getGcsLink())))
                .build();
    }*/
}
