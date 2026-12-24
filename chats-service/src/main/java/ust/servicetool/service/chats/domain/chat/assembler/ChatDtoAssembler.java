package ust.servicetool.service.chats.domain.chat.assembler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.assembler.AbstractDtoAssemblerBuilder;
import ust.servicetool.common.services.domain.UuidBaseEntity;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMapper;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMemberMapper;
import ust.servicetool.service.chats.domain.chat.service.ChatMemberService;
import ust.servicetool.service.chats.domain.message.assembler.MessageDtoAssembler;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.domain.request.service.ServiceRequestService;
import ust.servicetool.service.chats.domain.user.service.UserService;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ChatDtoAssembler {

    private final ChatMapper chatMapper;
    private final UserService userService;
    private final ChatMemberMapper chatMemberMapper;
    private final MessageService messageService;
    private final SecurityProvider securityProvider;
    private final ServiceRequestService serviceRequestService;
    private final MessageDtoAssembler messageDtoAssembler;
    private final ChatMemberService chatMemberService;

    public ChatDto toDto(Chat chat) {
        return chatDtoAssembler(chat)
                .withMembers()
                .withLastMessage()
                .withUnread()
                .withServiceRequest()
                .assemble();
    }

    public ChatDto toDto(Chat chat, Long userId) {
        return chatDtoAssembler(chat)
                .withMembers()
                .withLastMessage()
                .withUnread(userId)
                .withServiceRequest()
                .assemble();
    }

    public List<ChatDto> toDtos(Collection<Chat> chats) {
        return chatDtosAssembler(chats)
                .withMembers()
                .withLastMessage()
                .withUnread()
                .withServiceRequest()
                .assemble();
    }

    public Map<Long, ChatDto> toDtosByMembers(Chat chat) {
        var builder = chatDtoAssembler(chat)
                .withMembers()
                .withLastMessage()
                .withServiceRequest();
        var chatDto = builder.assemble();
        var userIds = builder.fetchMemberUserIds();
        var unreadCounts = messageService.getUnreadCountsByChatIdAndUserIds(chat.getId(), userIds);
        return userIds.stream()
                .collect(Collectors.toMap(Function.identity(), userId -> chatDto.toBuilder()
                        .unread(unreadCounts.getOrDefault(userId, 0L))
                        .build()));
    }

    public ChatDtoAssemblerBuilder<ChatDto> chatDtoAssembler(Chat chat) {
        return new ChatDtoAssemblerBuilder<>(Collections.singletonList(chat),
                AbstractDtoAssemblerBuilder::firstOrNull);
    }

    public ChatDtoAssemblerBuilder<List<ChatDto>> chatDtosAssembler(Collection<Chat> chats) {
        return new ChatDtoAssemblerBuilder<>(chats, Function.identity());
    }

    public class ChatDtoAssemblerBuilder<R> extends AbstractDtoAssemblerBuilder<Chat, ChatDto, R> {

        private final Set<UUID> chatIds;

        private Map<UUID, List<ChatMember>> membersByChatId;
        private Map<Long, UserBaseInfoCommonDto> usersById = Map.of();
        private Map<UUID, MessageDto> lastMessagesByChatId;
        private Map<UUID, Long> unreadCountsByChatId;
        private Map<Long, ServiceRequestCommonDto> serviceRequestsById;

        private ChatDtoAssemblerBuilder(Collection<Chat> chats, Function<List<ChatDto>, R> resultMapper) {
            super(chats, resultMapper);
            chatIds = entities.stream()
                    .map(UuidBaseEntity::getId)
                    .collect(Collectors.toSet());
        }

        public ChatDtoAssemblerBuilder<R> withMembers() {
            membersByChatId = chatMemberService.findAllByChatIds(chatIds).stream()
                    .collect(Collectors.groupingBy(chatMember -> chatMember.getChat().getId()));
            usersById = userService.getAllByIds(fetchMemberUserIds()).stream()
                    .collect(Collectors.toMap(UserBaseInfoCommonDto::getId, Function.identity()));
            return this;
        }

        public ChatDtoAssemblerBuilder<R> withLastMessage() {
            var messageIds = entities.stream()
                    .map(Chat::getLastMessageId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            var messages = messageService.getAllByIdsOrThrow(messageIds);
            lastMessagesByChatId = messageDtoAssembler.messageDtosAssembler(messages)
                    .withSender(usersById)
                    .withDocumentsCount()
                    .assemble()
                    .stream()
                    .collect(Collectors.toMap(messageDto -> messageDto.getChat().getId(), Function.identity()));
            return this;
        }

        public ChatDtoAssemblerBuilder<R> withUnread() {
            return withUnread(securityProvider.fetchUserId());
        }

        public ChatDtoAssemblerBuilder<R> withUnread(Long userId) {
            unreadCountsByChatId = messageService.getUnreadCountsByChatIdsAndUserId(chatIds, userId);
            return this;
        }

        public ChatDtoAssemblerBuilder<R> withServiceRequest() {
            var serviceRequestIds = entities.stream()
                    .map(Chat::getServiceRequestId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            serviceRequestsById = serviceRequestService.getAllByIds(serviceRequestIds).stream()
                    .collect(Collectors.toMap(ServiceRequestCommonDto::getId, Function.identity()));
            return this;
        }

        @Override
        protected ChatDto assembleDto(Chat chat) {
            var chatDto = chatMapper.toDto(chat);
            var members = getIfLoaded(membersByChatId, chat.getId(), List.of());
            chatDto.setMembers(chatMemberMapper.toDtos(members, usersById));
            chatDto.setLastMessage(getIfLoaded(lastMessagesByChatId, chat.getId(), null));
            chatDto.setUnread(getIfLoaded(unreadCountsByChatId, chat.getId(), 0L));
            chatDto.setServiceRequest(getIfLoaded(serviceRequestsById, chat.getServiceRequestId(), null));
            return chatDto;
        }

        private Set<Long> fetchMemberUserIds() {
            return membersByChatId.values().stream()
                    .flatMap(Collection::stream)
                    .map(ChatMember::getUserId)
                    .collect(Collectors.toSet());
        }
    }
}
