package ust.servicetool.service.chats.domain.message.assembler;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.assembler.AbstractDtoAssemblerBuilder;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.domain.UuidBaseEntity;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.common.services.utils.DateTimeUtils;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.dto.ChatMemberDto;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMemberMapper;
import ust.servicetool.service.chats.domain.chat.service.ChatMemberService;
import ust.servicetool.service.chats.domain.document.MessageDocument;
import ust.servicetool.service.chats.domain.document.dto.MessageDocumentDto;
import ust.servicetool.service.chats.domain.document.mapper.MessageDocumentMapper;
import ust.servicetool.service.chats.domain.document.service.MessageDocumentService;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageActionType;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.mapper.MessageMapper;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.domain.user.service.UserService;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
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
    private final MessageDocumentService messageDocumentService;
    private final ChatMemberService chatMemberService;
    private final ChatMemberMapper chatMemberMapper;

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

    public List<MessageDto> toDtos(Collection<Message> messages) {
        return messageDtosAssembler(messages)
                .withDocuments()
                .withSeen()
                .withSeenBy()
                .withSender()
                .assemble();
    }

    public MessageDtoAssemblerBuilder<MessageDto> messageDtoAssembler(Message message) {
        return new MessageDtoAssemblerBuilder<>(Collections.singletonList(message),
                AbstractDtoAssemblerBuilder::firstOrNull);
    }

    public MessageDtoAssemblerBuilder<List<MessageDto>> messageDtosAssembler(Collection<Message> messages) {
        return new MessageDtoAssemblerBuilder<>(messages, Function.identity());
    }

    public class MessageDtoAssemblerBuilder<R> extends AbstractDtoAssemblerBuilder<Message, MessageDto, R> {

        private final Set<UUID> messageIds;

        private boolean documentUploadUrlsIncluded;
        private Map<Long, ChatMember> sendersById;
        private Map<UUID, ChatMemberDto> senderDtosByMessageId;
        private Map<UUID, List<MessageDocument>> documentsByMessageId;
        private Map<UUID, Integer> documentsCountsByMessageId;
        private Map<UUID, Boolean> seenByMessageId;
        private Map<UUID, Set<Long>> seenByUserIdsByMessageId;

        private MessageDtoAssemblerBuilder(Collection<Message> messages,
                                           Function<List<MessageDto>, R> resultMapper) {
            super(messages, resultMapper);
            messageIds = entities.stream()
                    .map(UuidBaseEntity::getId)
                    .collect(Collectors.toSet());
        }

        public MessageDtoAssemblerBuilder<R> withSender() {
            return withSender(Map.of());
        }

        public MessageDtoAssemblerBuilder<R> withSender(Map<Long, UserBaseInfoCommonDto> loadedUsersById) {
            loadSenders();
            var usersById = new HashMap<>(loadedUsersById);
            var notLoadedUserIds = sendersById.values().stream()
                    .map(ChatMember::getUserId)
                    .filter(userId -> !usersById.containsKey(userId))
                    .collect(Collectors.toSet());
            if (!notLoadedUserIds.isEmpty()) {
                userService.getAllByIds(notLoadedUserIds).forEach(user -> usersById.put(user.getId(), user));
            }
            senderDtosByMessageId = new HashMap<>();
            entities.forEach(message -> findSender(message).ifPresent(sender ->
                    senderDtosByMessageId.put(message.getId(),
                            buildSenderDto(sender, usersById.get(sender.getUserId())))));
            return this;
        }

        public MessageDtoAssemblerBuilder<R> withDocuments() {
            documentsByMessageId = new HashMap<>();
            var notLoadedMessageIds = new HashSet<UUID>();
            entities.forEach(message -> {
                if (Hibernate.isInitialized(message.getDocuments())) {
                    documentsByMessageId.put(message.getId(), message.getDocuments());
                } else {
                    notLoadedMessageIds.add(message.getId());
                }
            });
            messageDocumentService.findAllByMessageIds(notLoadedMessageIds).forEach(messageDocument ->
                    documentsByMessageId
                            .computeIfAbsent(messageDocument.getMessage().getId(), ignored -> new ArrayList<>())
                            .add(messageDocument));
            return this;
        }

        public MessageDtoAssemblerBuilder<R> withDocumentsAndUploadUrls() {
            documentUploadUrlsIncluded = true;
            return withDocuments();
        }

        public MessageDtoAssemblerBuilder<R> withDocumentsCount() {
            documentsCountsByMessageId = new HashMap<>();
            var notLoadedMessageIds = new HashSet<UUID>();
            entities.forEach(message -> {
                if (Hibernate.isInitialized(message.getDocuments())) {
                    documentsCountsByMessageId.put(message.getId(), message.getDocuments().size());
                } else {
                    notLoadedMessageIds.add(message.getId());
                }
            });
            documentsCountsByMessageId.putAll(messageDocumentService.countByMessageIds(notLoadedMessageIds));
            return this;
        }

        public MessageDtoAssemblerBuilder<R> withSeen() {
            return withSeen(securityProvider.fetchUserId());
        }

        public MessageDtoAssemblerBuilder<R> withSeen(Long userId) {
            var chatIds = entities.stream()
                    .map(message -> message.getChat().getId())
                    .collect(Collectors.toSet());
            var userMembersByChatId = chatMemberService.findAllByChatIds(chatIds).stream()
                    .filter(chatMember -> Objects.equals(chatMember.getUserId(), userId))
                    .collect(Collectors.toMap(chatMember -> chatMember.getChat().getId(), Function.identity()));
            loadSenders();
            seenByMessageId = entities.stream()
                    .collect(Collectors.toMap(UuidBaseEntity::getId, message -> isSentBy(message, userId)
                            || isSeenBy(message, userMembersByChatId.get(message.getChat().getId()))));
            return this;
        }

        public MessageDtoAssemblerBuilder<R> withSeenBy() {
            seenByUserIdsByMessageId = messageService.getSeenByUsers(messageIds);
            return this;
        }

        @Override
        protected MessageDto assembleDto(Message message) {
            var messageDto = messageMapper.toDto(message);
            var documents = getIfLoaded(documentsByMessageId, message.getId(), List.of());
            messageDto.setSender(getIfLoaded(senderDtosByMessageId, message.getId(), null));
            messageDto.setDocuments(assembleDocumentDtos(documents));
            messageDto.setDocumentsCount(getIfLoaded(documentsCountsByMessageId, message.getId(), 0));
            messageDto.setSeen(getIfLoaded(seenByMessageId, message.getId(), null));
            messageDto.setSeenBy(getIfLoaded(seenByUserIdsByMessageId, message.getId(), Set.of()));
            return messageDto;
        }

        private void loadSenders() {
            if (sendersById != null) {
                return;
            }
            sendersById = new HashMap<>();
            var notLoadedSenderIds = new HashSet<Long>();
            entities.stream()
                    .map(Message::getSender)
                    .filter(Objects::nonNull)
                    .forEach(sender -> {
                        if (Hibernate.isInitialized(sender)) {
                            sendersById.put(sender.getId(), sender);
                        } else {
                            notLoadedSenderIds.add(sender.getId());
                        }
                    });
            chatMemberService.findAllByIds(notLoadedSenderIds)
                    .forEach(sender -> sendersById.put(sender.getId(), sender));
        }

        private Optional<ChatMember> findSender(Message message) {
            return Optional.ofNullable(message.getSender())
                    .map(sender -> sendersById.get(sender.getId()));
        }

        private ChatMemberDto buildSenderDto(ChatMember sender, UserBaseInfoCommonDto user) {
            return user == null ? chatMemberMapper.toDto(sender) : chatMemberMapper.toDto(sender, user);
        }

        private boolean isSentBy(Message message, Long userId) {
            return findSender(message)
                    .filter(sender -> Objects.equals(sender.getUserId(), userId))
                    .isPresent();
        }

        private boolean isSeenBy(Message message, ChatMember chatMember) {
            return chatMember != null
                   && chatMember.getLastSeenMessageAt() != null
                   && message.getProcessedAt() != null
                   && DateTimeUtils.isBeforeOrEqual(message.getProcessedAt(), chatMember.getLastSeenMessageAt());
        }

        private List<MessageDocumentDto> assembleDocumentDtos(List<MessageDocument> messageDocuments) {
            if (messageDocuments == null) {
                return null;
            }
            return messageDocuments.stream()
                    .filter(messageDocument -> messageDocument.getDocument() != null)
                    .map(this::assembleDocumentDto)
                    .toList();
        }

        private MessageDocumentDto assembleDocumentDto(MessageDocument messageDocument) {
            var document = messageDocument.getDocument();
            var url = fileStorageService.getLink(document);
            var poster = document.getPoster();
            var posterUrl = fileStorageService.getLink(poster);
            String uploadUrl = null;
            List<DocumentUploadPartDto> uploadParts = null;
            String posterUploadUrl = null;
            if (documentUploadUrlsIncluded && !messageDocument.getProcessed()) {
                if (StringUtils.isNotBlank(document.getS3UploadId())) {
                    uploadParts = fileStorageService.getUploadPartLinks(document);
                } else {
                    uploadUrl = fileStorageService.getUploadLink(document);
                }
                posterUploadUrl = fileStorageService.getUploadLink(poster);
            }
            return messageDocumentMapper.toDto(document, url, uploadUrl, uploadParts, posterUrl, posterUploadUrl,
                    messageDocument.getTemporaryId());
        }
    }
}
