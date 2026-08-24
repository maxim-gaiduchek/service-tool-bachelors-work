package ust.servicetool.service.chats.domain.chat.assembler;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.SetUtils;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.domain.UuidBaseEntity;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMapper;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMemberMapper;
import ust.servicetool.service.chats.domain.message.assembler.MessageDtoAssembler;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.domain.request.service.ServiceRequestService;
import ust.servicetool.service.chats.domain.user.service.UserService;

import java.security.Principal;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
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

    public ChatDto toDto(Chat chat) {
        return chatDtoAssembler(chat)
                .withMembers()
                .withLastMessage()
                .withUnread()
                .withServiceRequest()
                .assemble();
    }

    public ChatDto toDto(Chat chat, Principal principal) {
        return chatDtoAssembler(chat)
                .withMembers()
                .withLastMessage()
                .withUnread(principal)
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

    public List<ChatDto> toDtos(Collection<Chat> chats, Principal principal) {
        return chatDtosAssembler(chats)
                .withMembers()
                .withLastMessage()
                .withUnread(principal)
                .withServiceRequest()
                .assemble();
    }

    // builders

    public ChatDtoAssemblerBuilder chatDtoAssembler(Chat chat) {
        return new ChatDtoAssemblerBuilder(chat);
    }

    public ChatDtosAssemblerBuilder chatDtosAssembler(Collection<Chat> chats) {
        return new ChatDtosAssemblerBuilder(chats);
    }

    // chat dto builder

    public abstract class AbstractChatDtoAssemblerBuilder<T extends AbstractChatDtoAssemblerBuilder<T, D>, D> {

        protected final Collection<Chat> chats;
        protected final Set<UUID> chatIds;

        protected Map<UUID, List<UserBaseInfoCommonDto>> usersToChatMap = new HashMap<>();
        protected Map<UUID, MessageDto> lastMessageDtosToChatMap = new HashMap<>();
        protected Map<UUID, Long> unreadCountsToChatMap = new HashMap<>();
        protected Map<Long, ServiceRequestCommonDto> serviceRequestsMap = new HashMap<>();

        protected final Map<Long, UserBaseInfoCommonDto> allUsersMap = new HashMap<>();

        protected AbstractChatDtoAssemblerBuilder(Collection<Chat> chats) {
            this.chats = CollectionUtils.emptyIfNull(chats).stream()
                    .filter(Objects::nonNull)
                    .toList();
            chatIds = this.chats.stream()
                    .map(UuidBaseEntity::getId)
                    .collect(Collectors.toSet());
        }

        public T withMembers() {
            var userIds = chats.stream()
                    .map(Chat::getMembers)
                    .flatMap(Collection::stream)
                    .map(ChatMember::getUserId)
                    .collect(Collectors.toSet());
            var usersMap = fetchUsers(userIds, allUsersMap);
            usersToChatMap = chats.stream()
                    .collect(Collectors.toMap(UuidBaseEntity::getId, chat -> chat.getMembers().stream()
                            .map(ChatMember::getUserId)
                            .map(usersMap::get)
                            .toList()));
            return self();
        }

        public T withLastMessage() {
            var messageIds = chats.stream()
                    .map(Chat::getLastMessageId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            var messages = messageService.getAllByIdsOrThrow(messageIds);
            var messageIdToChatIdMap = messages.stream()
                    .filter(message -> message.getChat() != null)
                    .filter(message -> message.getChat().getId() != null)
                    .collect(Collectors.toMap(UuidBaseEntity::getId, message -> message.getChat().getId()));
            lastMessageDtosToChatMap = messageDtoAssembler.messageDtosAssembler(messages)
                    .withSender()
                    .withDocumentsCount()
                    .assemble()
                    .stream()
                    .collect(Collectors.toMap(messageDto -> messageIdToChatIdMap.get(messageDto.getId()),
                            Function.identity()));
            return self();
        }

        public T withUnread() {
            var userId = securityProvider.fetchUserId();
            return withUnread(userId);
        }

        public T withUnread(Principal principal) {
            var userId = securityProvider.fetchUserId(principal);
            return withUnread(userId);
        }

        public T withUnread(Long userId) {
            unreadCountsToChatMap = messageService.getUnreadCountsByChatIdsAndUserId(chatIds, userId);
            return self();
        }

        public T withServiceRequest() {
            var serviceRequestIds = chats.stream()
                    .map(Chat::getServiceRequestId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            serviceRequestsMap = serviceRequestService.getAllByIds(serviceRequestIds).stream()
                    .collect(Collectors.toMap(ServiceRequestCommonDto::getId, Function.identity()));
            return self();
        }

        protected abstract T self();

        public abstract D assemble();

        protected ChatDto assembleChatDto(Chat chat) {
            if (chat == null) {
                return null;
            }
            var chatDto = chatMapper.toDto(chat);
            var usersMap = usersToChatMap.get(chat.getId()).stream()
                    .collect(Collectors.toMap(UserBaseInfoCommonDto::getId, Function.identity()));
            var memberDtos = chatMemberMapper.toDtos(chat.getMembers(), usersMap);
            var lastMessageDto = lastMessageDtosToChatMap.get(chat.getId());
            var unread = unreadCountsToChatMap.get(chat.getId());
            var serviceRequest = serviceRequestsMap.get(chat.getServiceRequestId());
            chatDto.setMembers(memberDtos);
            chatDto.setLastMessage(lastMessageDto);
            chatDto.setUnread(unread);
            chatDto.setServiceRequest(serviceRequest);
            return chatDto;
        }
    }

    public class ChatDtosAssemblerBuilder extends AbstractChatDtoAssemblerBuilder<ChatDtosAssemblerBuilder, List<ChatDto>> {

        public ChatDtosAssemblerBuilder(Collection<Chat> chats) {
            super(chats);
        }

        @Override
        protected ChatDtosAssemblerBuilder self() {
            return this;
        }

        @Override
        public List<ChatDto> assemble() {
            return chats.stream()
                    .map(this::assembleChatDto)
                    .toList();
        }
    }

    public class ChatDtoAssemblerBuilder extends AbstractChatDtoAssemblerBuilder<ChatDtoAssemblerBuilder, ChatDto> {

        private final Chat chat;

        public ChatDtoAssemblerBuilder(Chat chat) {
            super(Optional.ofNullable(chat).map(List::of).orElse(null));
            this.chat = chat;
        }

        @Override
        protected ChatDtoAssemblerBuilder self() {
            return this;
        }

        @Override
        public ChatDto assemble() {
            return Optional.ofNullable(chat)
                    .map(this::assembleChatDto)
                    .orElse(null);
        }
    }

    // common for builders

    private Map<Long, UserBaseInfoCommonDto> fetchUsers(Set<Long> userIds, Map<Long, UserBaseInfoCommonDto> usersCache) {
        cacheUsers(userIds, usersCache);
        return userIds.stream()
                .map(usersCache::get)
                .collect(Collectors.toMap(UserBaseInfoCommonDto::getId, Function.identity()));
    }

    private void cacheUsers(Set<Long> userIds, Map<Long, UserBaseInfoCommonDto> usersCache) {
        var userIdsToFetch = SetUtils.difference(userIds, usersCache.keySet());
        if (!userIdsToFetch.isEmpty()) {
            var fetchedBranchOfficesMap = userService.getAllByIds(userIdsToFetch).stream()
                    .collect(Collectors.toMap(UserBaseInfoCommonDto::getId, Function.identity()));
            usersCache.putAll(fetchedBranchOfficesMap);
        }
    }
}
