package ust.servicetool.service.chats.controller.chat;

import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.domain.count.dto.CountDto;
import ust.servicetool.common.services.domain.count.mapper.CountMapper;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.chats.domain.chat.ChatHistoryType;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.assembler.ChatDtoAssembler;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.service.ChatService;
import ust.servicetool.service.chats.domain.chat.validation.group.CreateServiceRequestChatGroup;
import ust.servicetool.service.chats.domain.message.assembler.MessageDtoAssembler;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/chats")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;
    private final SecurityProvider securityProvider;
    private final ChatDtoAssembler chatDtoAssembler;
    private final MessageService messageService;
    private final MessageDtoAssembler messageDtoAssembler;
    private final CountMapper countMapper;

    @GetMapping("/{id}")
    @PreAuthorize("@accessService.hasAccessToChat(#id)")
    public ChatDto getById(@PathVariable UUID id) {
        var chat = chatService.getByIdOrThrow(id);
        return chatDtoAssembler.toDto(chat);
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("@accessService.isAuthenticatedUserId(#userId)")
    public List<ChatDto> getByUser(@PathVariable Long userId) {
        var chats = chatService.findAllByUserId(userId);
        return chatDtoAssembler.toDtos(chats);
    }

    @GetMapping("/service-requests/{serviceRequestId}")
    @PreAuthorize("@accessService.hasAccessToServiceRequestChat(#serviceRequestId)")
    public ChatDto getByServiceRequestId(@PathVariable Long serviceRequestId) {
        var chat = chatService.joinServiceRequestChat(serviceRequestId, securityProvider.fetchUserId());
        return chatDtoAssembler.toDto(chat);
    }

    @GetMapping("/users/{userId}/unread")
    @PreAuthorize("@accessService.isAuthenticatedUserId(#userId)")
    public CountDto getUserUnread(@PathVariable Long userId) {
        var unread = messageService.countUnreadByUserId(userId);
        return countMapper.build(unread);
    }

    @GetMapping("/{chatId}/messages/history")
    @PreAuthorize("@accessService.hasAccessToChat(#chatId)")
    public List<MessageDto> getChatHistory(@PathVariable UUID chatId,
                                           @RequestParam(required = false) ZonedDateTime offset,
                                           @RequestParam ChatHistoryType historyType) {
        var messages = messageService.getChatHistory(chatId, offset, historyType);
        return messageDtoAssembler.toDtos(messages);
    }

    @PostMapping
    @PreAuthorize("@accessService.canCreateChat(#chatDto)")
    public ChatDto create(@RequestBody @Validated(CreateGroup.class) ChatDto chatDto) {
        var chat = chatService.create(chatDto);
        return chatDtoAssembler.toDto(chat);
    }

    @PostMapping("/service-requests")
    @PreAuthorize("@accessService.canCreateServiceRequestChat(#chatDto.serviceRequest.id)")
    public ChatDto createServiceRequest(@RequestBody @Validated(CreateServiceRequestChatGroup.class) ChatDto chatDto) {
        chatDto.setType(ChatType.SERVICE_REQUEST);
        var chat = chatService.create(chatDto);
        return chatDtoAssembler.toDto(chat);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@accessService.canUpdateChat(#id)")
    public ChatDto update(@PathVariable UUID id, @RequestBody @Validated(UpdateGroup.class) ChatDto chatDto) {
        var chat = chatService.update(id, chatDto);
        return chatDtoAssembler.toDto(chat);
    }
}
