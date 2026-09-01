package ust.servicetool.service.chats.domain.message.assembler;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.domain.UuidBaseEntity;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.common.services.utils.DateTimeUtils;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.utils.ChatUtils;
import ust.servicetool.service.chats.domain.document.MessageDocument;
import ust.servicetool.service.chats.domain.document.mapper.MessageDocumentMapper;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageActionType;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.mapper.MessageMapper;
import ust.servicetool.service.chats.domain.message.service.MessageService;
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
public class MessageDtoAssembler {

    private final MessageService messageService;
    private final MessageMapper messageMapper;
    private final SecurityProvider securityProvider;
    private final FileStorageService fileStorageService;
    private final UserService userService;
    private final MessageDocumentMapper messageDocumentMapper;

    public MessageDto toDto(Message message) {
        return messageDtoAssembler(message)
                .withDocuments()
                .withSeen()
                .withSeenBy()
                .withSender()
                .assemble();
    }

    public MessageDto toSendDto(Message message, Long userId) {
        var messageDto = messageDtoAssembler(message)
                .withDocuments()
                .withSender()
                .assemble();
        messageDto.setActionType(MessageActionType.SEND);
        messageDto.setSeenBy(Set.of(userId));
        return messageDto;
    }

    public MessageDto toSeenDto(Message message) {
        var messageDto = messageDtoAssembler(message)
                .withSeenBy()
                .assemble();
        messageDto.setActionType(MessageActionType.SEEN);
        return messageDto;
    }

    public MessageDto toEditDto(Message message) {
        var messageDto = messageDtoAssembler(message)
                .withDocuments()
                .assemble();
        messageDto.setActionType(MessageActionType.EDIT);
        return messageDto;
    }

    public MessageDto toDeleteDto(Message message) {
        var messageDto = messageDtoAssembler(message)
                .assemble();
        messageDto.setActionType(MessageActionType.DELETE);
        return messageDto;
    }

    public List<MessageDto> toDtos(List<Message> messages) {
        return messageDtosAssembler(messages)
                .withDocuments()
                .withSeen()
                .withSeenBy()
                .withSender()
                .assemble();
    }

    // builders

    public MessageDtoAssemblerBuilder messageDtoAssembler(Message message) {
        return new MessageDtoAssemblerBuilder(message, false);
    }

    public MessageDtoAssemblerBuilder messageDtoAssembler(Message message, boolean withDocumentUploadUrls) {
        return new MessageDtoAssemblerBuilder(message, withDocumentUploadUrls);
    }

    public MessageDtosAssemblerBuilder messageDtosAssembler(Collection<Message> messages) {
        return new MessageDtosAssemblerBuilder(messages, false);
    }

    public MessageDtosAssemblerBuilder messageDtosAssembler(Collection<Message> messages, boolean withDocumentUploadUrls) {
        return new MessageDtosAssemblerBuilder(messages, withDocumentUploadUrls);
    }

    // chat dto builder

    public abstract class AbstractMessageDtoAssemblerBuilder<T extends AbstractMessageDtoAssemblerBuilder<T, D>, D> {

        protected final Collection<Message> messages;
        protected final Set<UUID> messageIds;
        protected final boolean withDocumentUploadUrls;

        protected Map<UUID, UserBaseInfoCommonDto> senderUsersToMessageMap = new HashMap<>();
        protected Map<UUID, List<MessageDocument>> messageDocumentsToMessageMap = new HashMap<>();
        protected Map<UUID, Integer> documentsCountToMessageMap = new HashMap<>();
        protected Map<UUID, Boolean> seenToMessageMap = new HashMap<>();
        protected Map<UUID, Set<Long>> seenByToMessageMap = new HashMap<>();

        protected AbstractMessageDtoAssemblerBuilder(Collection<Message> messages, boolean withDocumentUploadUrls) {
            this.messages = CollectionUtils.emptyIfNull(messages).stream()
                    .filter(Objects::nonNull)
                    .toList();
            messageIds = this.messages.stream()
                    .map(UuidBaseEntity::getId)
                    .collect(Collectors.toSet());
            this.withDocumentUploadUrls = withDocumentUploadUrls;
        }

        public T withSender() {
            var userIds = messages.stream()
                    .map(Message::getSender)
                    .map(ChatMember::getUserId)
                    .collect(Collectors.toSet());
            var usersMap = userService.getAllByIds(userIds).stream()
                    .collect(Collectors.toMap(UserBaseInfoCommonDto::getId, Function.identity()));
            senderUsersToMessageMap = messages.stream()
                    .collect(Collectors.toMap(UuidBaseEntity::getId,
                            message -> usersMap.get(message.getSender().getUserId())));
            return self();
        }

        public T withDocuments() {
            messageDocumentsToMessageMap = messages.stream()
                    .collect(Collectors.toMap(UuidBaseEntity::getId, Message::getDocuments)); // TODO request
            return self();
        }

        public T withDocumentsCount() {
            documentsCountToMessageMap = messages.stream()
                    .collect(Collectors.toMap(UuidBaseEntity::getId, message -> message.getDocuments().size())); // TODO request
            return self();
        }

        public T withSeen() {
            var userId = securityProvider.fetchUserId();
            return withSeen(userId);
        }

        public T withSeen(Principal principal) {
            var userId = securityProvider.fetchUserId(principal);
            return withSeen(userId);
        }

        public T withSeen(Long userId) {
            if (messages.isEmpty()) {
                return self();
            }
            // Considering that all messages are from one chat
            var chat = messages.stream()
                    .map(Message::getChat)
                    .findFirst()
                    .orElseThrow();
            var chatMember = ChatUtils.fetchChatMember(chat, userId);
            seenToMessageMap = messages.stream()
                    .collect(Collectors.toMap(UuidBaseEntity::getId,
                            message ->
                                    Objects.equals(message.getSender().getUserId(), userId) ||
                                    chatMember.getLastSeenMessageAt() != null &&
                                    message.getProcessedAt() != null &&
                                    DateTimeUtils.isBeforeOrEqual(message.getProcessedAt(), chatMember.getLastSeenMessageAt())));
            return self();
        }

        public T withSeenBy() {
            seenByToMessageMap = messageService.getSeenByUsers(messageIds);
            return self();
        }

        protected abstract T self();

        public abstract D assemble();

        protected MessageDto assembleMessageDto(Message message) {
            if (message == null) {
                return null;
            }
            var messageDto = messageMapper.toDto(message);
            var senderUser = senderUsersToMessageMap.get(message.getId());
            var documents = messageDocumentsToMessageMap.getOrDefault(message.getId(), List.of()).stream()
                    .map(messageDocument -> {
                        var document = messageDocument.getDocument();
                        if (document == null) {
                            return null;
                        }
                        var url = fileStorageService.getLink(document);
                        String uploadUrl = null;
                        if (withDocumentUploadUrls) {
                            uploadUrl = fileStorageService.getUploadLink(document);
                        }
                        return messageDocumentMapper.toDto(document, url, uploadUrl, messageDocument.getTemporaryId());
                    })
                    .filter(Objects::nonNull)
                    .toList();
            var documentsCount = documentsCountToMessageMap.get(message.getId());
            var seen = seenToMessageMap.get(message.getId());
            var seenBy = seenByToMessageMap.get(message.getId());
            if (senderUser != null) {
                messageDto.getSender().setUser(senderUser);
            }
            messageDto.setDocuments(documents);
            messageDto.setDocumentsCount(documentsCount);
            messageDto.setSeen(seen);
            messageDto.setSeenBy(seenBy);
            return messageDto;
        }
    }

    public class MessageDtosAssemblerBuilder extends AbstractMessageDtoAssemblerBuilder<MessageDtoAssembler.MessageDtosAssemblerBuilder, List<MessageDto>> {

        public MessageDtosAssemblerBuilder(Collection<Message> chats, boolean withDocumentUploadUrls) {
            super(chats, withDocumentUploadUrls);
        }

        @Override
        protected MessageDtoAssembler.MessageDtosAssemblerBuilder self() {
            return this;
        }

        @Override
        public List<MessageDto> assemble() {
            return messages.stream()
                    .map(this::assembleMessageDto)
                    .toList();
        }
    }

    public class MessageDtoAssemblerBuilder extends AbstractMessageDtoAssemblerBuilder<MessageDtoAssembler.MessageDtoAssemblerBuilder, MessageDto> {

        private final Message message;

        public MessageDtoAssemblerBuilder(Message message, boolean withDocumentUploadUrls) {
            super(Optional.ofNullable(message).map(List::of).orElse(null), withDocumentUploadUrls);
            this.message = message;
        }

        @Override
        protected MessageDtoAssembler.MessageDtoAssemblerBuilder self() {
            return this;
        }

        @Override
        public MessageDto assemble() {
            return Optional.ofNullable(message)
                    .map(this::assembleMessageDto)
                    .orElse(null);
        }
    }
}
