package ust.servicetool.service.chats.domain.message.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.eventnotifications.s3.model.S3EventNotificationRecord;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.common.services.domain.UuidBaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatHistoryType;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.service.ChatMemberService;
import ust.servicetool.service.chats.domain.chat.service.ChatProducer;
import ust.servicetool.service.chats.domain.chat.service.ChatService;
import ust.servicetool.service.chats.domain.chat.utils.ChatUtils;
import ust.servicetool.service.chats.domain.document.MessageDocument;
import ust.servicetool.service.chats.domain.document.service.MessageDocumentService;
import ust.servicetool.service.chats.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageType;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.exception.code.MessageExceptionCode;
import ust.servicetool.service.chats.domain.message.mapper.MessageMapper;
import ust.servicetool.service.chats.domain.message.projection.ChatMemberUnreadCountProjection;
import ust.servicetool.service.chats.domain.message.projection.ChatUnreadCountProjection;
import ust.servicetool.service.chats.domain.message.projection.MessageSeenByProjection;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;
import ust.servicetool.service.chats.domain.message.service.MessageProducer;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.domain.message.strategy.history.ChatHistoryStrategy;
import ust.servicetool.service.chats.domain.message.strategy.history.CurrentChatHistoryStrategy;
import ust.servicetool.service.chats.domain.message.strategy.history.NewerChatHistoryStrategy;
import ust.servicetool.service.chats.domain.message.strategy.history.OlderChatHistoryStrategy;
import ust.servicetool.service.chats.utils.TransactionUtils;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final MessageMapper messageMapper;
    private final ErrorParamMapper errorParamMapper;
    private final ChatService chatService;
    private final SecurityProvider securityProvider;
    private final ChatMemberService chatMemberService;
    private final MessageDocumentService messageDocumentService;

    private final Map<ChatHistoryType, ChatHistoryStrategy> chatHistoryStrategies = new EnumMap<>(ChatHistoryType.class);
    private final CurrentChatHistoryStrategy currentChatHistoryStrategy;
    private final OlderChatHistoryStrategy olderChatHistoryStrategy;
    private final NewerChatHistoryStrategy newerChatHistoryStrategy;

    private static final int MESSAGE_DOCUMENT_MESSAGE_ID_INDEX = 3;
    private static final int MESSAGE_DOCUMENT_DOCUMENT_ID_INDEX = 5;
    private final MessageProducer messageProducer;
    private final ChatProducer chatProducer;

    @PostConstruct
    private void init() {
        chatHistoryStrategies.put(ChatHistoryType.CURRENT, currentChatHistoryStrategy);
        chatHistoryStrategies.put(ChatHistoryType.OLDER, olderChatHistoryStrategy);
        chatHistoryStrategies.put(ChatHistoryType.NEWER, newerChatHistoryStrategy);
    }

    @Override
    public Optional<Message> findById(UUID id) {
        return messageRepository.findById(id);
    }

    @Override
    public Message getByIdOrThrow(UUID id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(MessageExceptionCode.MESSAGE_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public List<Message> findAllByIds(Iterable<UUID> ids) {
        return messageRepository.findAllById(ids);
    }

    @Override
    public List<Message> getAllByIdsOrThrow(Iterable<UUID> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(UuidBaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(MessageExceptionCode.MESSAGE_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    public List<Message> getChatHistory(UUID chatId, ZonedDateTime offset, ChatHistoryType historyType) {
        checkHistoryOffset(offset, historyType);
        var chat = chatService.getByIdOrThrow(chatId);
        var strategy = chatHistoryStrategies.get(historyType);
        var userId = securityProvider.fetchUserId();
        return strategy.getHistory(chat, offset, userId);
    }

    @Override
    public Map<UUID, Long> getUnreadCountsByChatIdsAndUserId(Collection<UUID> chatIds, Long userId) {
        if (userId == null || CollectionUtils.isEmpty(chatIds)) {
            return Map.of();
        }
        return messageRepository.countUnreadByChatIdsAndUserId(chatIds, userId).stream()
                .collect(Collectors.toMap(ChatUnreadCountProjection::getChatId, ChatUnreadCountProjection::getUnreadCount));
    }

    @Override
    public Map<Long, Long> getUnreadCountsByChatIdAndUserIds(UUID chatId, Collection<Long> userIds) {
        if (chatId == null || CollectionUtils.isEmpty(userIds)) {
            return Map.of();
        }
        return messageRepository.countUnreadByChatIdAndUserIds(chatId, userIds).stream()
                .collect(Collectors.toMap(ChatMemberUnreadCountProjection::getUserId,
                        ChatMemberUnreadCountProjection::getUnreadCount));
    }

    @Override
    public Map<UUID, Set<Long>> getSeenByUsers(Collection<UUID> messageIds) {
        return messageRepository.findSeenByUsers(messageIds).stream()
                .collect(Collectors.groupingBy(MessageSeenByProjection::getMessageId,
                        Collectors.mapping(MessageSeenByProjection::getUserId, Collectors.toSet())));
    }

    @Override
    public Long countUnreadByUserId(Long userId) {
        return messageRepository.countUnreadByUserId(userId);
    }

    @Override
    public Message save(Message message) {
        return messageRepository.save(message);
    }

    @Override
    @Transactional
    public Message save(MessageDto messageDto) {
        var senderUserId = securityProvider.fetchUserId();
        return save(messageDto, senderUserId);
    }

    @Override
    @Transactional
    public Message save(MessageDto messageDto, Long senderUserId) {
        checkMessageContentIsEmpty(messageDto);
        messageDocumentService.checkDocumentsCreationPossibility(resolveMessageType(messageDto),
                messageDto.getDocuments());
        normalizeContent(messageDto);
        var chat = chatService.getByIdOrThrow(messageDto.getChat().getId());
        chatService.checkChatIsOpen(chat);
        var chatMember = ChatUtils.fetchChatMember(chat, senderUserId);
        var message = messageMapper.toEntity(messageDto, chat, chatMember);
        enrichWithBaseInfo(message, messageDto);
        var savedMessage = save(message);
        enrichWithDocuments(savedMessage, messageDto);
        var updatedMessage = save(savedMessage);
        if (!updatedMessage.getProcessed()) {
            return updatedMessage;
        }
        enrichChatMemberWithLastReadMessage(updatedMessage, chatMember);
        enrichChatWithLastMessage(updatedMessage, chat);
        var savedChat = chatService.save(chat);
        updatedMessage.setChat(savedChat);
        return updatedMessage;
    }

    @Override
    @Transactional
    public Message updateSeenBy(MessageDto messageDto, Long seenByUserId) {
        var message = getByIdOrThrow(messageDto.getId());
        checkMessageProcessed(message);
        var chat = message.getChat();
        var chatMember = ChatUtils.fetchChatMember(chat, seenByUserId);
        if (isSeenAlready(message, chatMember)) {
            return message;
        }
        enrichChatMemberWithLastReadMessage(message, chatMember);
        chatMemberService.save(chatMember);
        return message;
    }

    @Override
    @Transactional
    public Message edit(MessageDto messageDto) {
        var message = getByIdOrThrow(messageDto.getId());
        chatService.checkChatIsOpen(message.getChat());
        checkMessageProcessed(message);
        checkMessageContentIsEmpty(messageDto, message.getType());
        normalizeContent(messageDto);
        message.setContent(messageDto.getContent());
        message.setEditedAt(ZonedDateTime.now());
        return messageRepository.save(message);
    }

    @Override
    @Transactional
    public void delete(MessageDto messageDto) {
        delete(messageDto.getId());
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        var message = getByIdOrThrow(id);
        chatService.checkChatIsOpen(message.getChat());
        checkMessageProcessed(message);
        var chatId = message.getChat().getId();
        var messageId = message.getId();
        messageDocumentService.deleteMessageDocuments(message);
        chatService.setLastMessageToPreviousMessage(chatId, messageId);
        chatMemberService.setLastSeenMessageToPreviousMessage(chatId, messageId);
        messageRepository.delete(message);
    }

    @Override
    @Transactional
    public Message uploadDocument(UUID id, MultipartFile file) {
        var message = getByIdOrThrow(id);
        chatService.checkChatIsOpen(message.getChat());
        var documents = messageDocumentService.uploadDocument(message, file);
        message.setDocuments(documents);
        return setMessageProcessedAndSave(message, documents);
    }

    @Override
    @Transactional
    public Message setMessageDocumentProcessedAndSend(S3EventNotificationRecord eventRecord) {
        var key = eventRecord.getS3().getObject().getKey();
        var parsedPath = key.split("/");
        var messageId = UUID.fromString(parsedPath[MESSAGE_DOCUMENT_MESSAGE_ID_INDEX]);
        var documentId = Long.parseLong(parsedPath[MESSAGE_DOCUMENT_DOCUMENT_ID_INDEX]);
        var message = getByIdOrThrow(messageId);
        if (message.getProcessed()) {
            return message;
        }
        var uploadedSize = eventRecord.getS3().getObject().getSizeAsLong();
        var marked = messageDocumentService.findByDocumentId(message, documentId)
                .filter(messageDocument -> !messageDocument.getProcessed())
                .map(messageDocument -> messageDocumentService.markUploaded(messageDocument, uploadedSize))
                .orElse(false);
        if (!marked) {
            return message;
        }
        var savedMessage = setMessageProcessedAndSave(message, message.getDocuments());
        if (!savedMessage.getProcessed()) {
            return savedMessage;
        }
        var savedChat = savedMessage.getChat();
        TransactionUtils.runAfterCommit(() -> {
            messageProducer.sendMessage(savedMessage.getId());
            chatProducer.sendUpdate(savedChat.getId());
        });
        return savedMessage;
    }

    @Override
    @Transactional(readOnly = true)
    public void completeDocumentUpload(UUID messageId, Long documentId, List<DocumentUploadPartDto> parts) {
        var message = getByIdOrThrow(messageId);
        chatService.checkChatIsOpen(message.getChat());
        messageDocumentService.completeDocumentUpload(message, documentId, parts);
    }

    @Override
    @Transactional
    public int deleteUnprocessedMessagesCreatedBefore(ZonedDateTime createdAt) {
        var messages = messageRepository.findAllByProcessedFalseAndCreatedAtBefore(createdAt);
        messages.forEach(message -> {
            var messageId = message.getId();
            var chatId = message.getChat().getId();
            messageDocumentService.deleteMessageDocuments(message);
            messageRepository.delete(message);
            TransactionUtils.runAfterCommit(() -> messageProducer.sendMessageDelete(messageId, chatId));
        });
        return messages.size();
    }

    private void checkHistoryOffset(ZonedDateTime offset, ChatHistoryType historyType) {
        if (offset == null && !ChatHistoryType.CURRENT.equals(historyType)) {
            throw new ValidationException(MessageExceptionCode.MESSAGE_HISTORY_OFFSET_IS_REQUIRED,
                    errorParamMapper.mapToParamDto(historyType));
        }
    }

    private boolean isSeenAlready(Message message, ChatMember chatMember) {
        var lastSeenMessageAt = chatMember.getLastSeenMessageAt();
        return lastSeenMessageAt != null && !message.getProcessedAt().isAfter(lastSeenMessageAt);
    }

    private void checkMessageContentIsEmpty(MessageDto messageDto) {
        if (isContentEmpty(messageDto)) {
            throw new ValidationException(MessageExceptionCode.MESSAGE_CONTENT_IS_EMPTY);
        }
    }

    private void checkMessageContentIsEmpty(MessageDto messageDto, MessageType messageType) {
        if (MessageType.TEXT.equals(messageType) && isContentEmpty(messageDto)) {
            throw new ValidationException(MessageExceptionCode.MESSAGE_CONTENT_IS_EMPTY);
        }
    }

    private void checkMessageProcessed(Message message) {
        if (!message.getProcessed()) {
            throw new ValidationException(MessageExceptionCode.MESSAGE_IS_NOT_PROCESSED,
                    errorParamMapper.mapToParamDto(message.getId()));
        }
    }

    private boolean isContentEmpty(MessageDto messageDto) {
        return StringUtils.isBlank(messageDto.getContent()) && CollectionUtils.isEmpty(messageDto.getDocuments());
    }

    private void normalizeContent(MessageDto messageDto) {
        var content = StringUtils.trimToNull(messageDto.getContent());
        messageDto.setContent(content);
    }

    private void enrichWithBaseInfo(Message message, MessageDto messageDto) {
        message.setDeleted(false);
        message.setType(resolveMessageType(messageDto));
        var uploaded = CollectionUtils.isEmpty(messageDto.getDocuments());
        if (uploaded) {
            message.setProcessedAt(ZonedDateTime.now());
            message.setProcessed(true);
            return;
        }
        message.setProcessed(false);
    }

    private MessageType resolveMessageType(MessageDto messageDto) {
        if (CollectionUtils.isEmpty(messageDto.getDocuments())) {
            return MessageType.TEXT;
        }
        if (MessageType.TYPES_WITH_FILES.contains(messageDto.getType())) {
            return messageDto.getType();
        }
        var onlyMedia = messageDto.getDocuments().stream()
                .allMatch(messageDocumentDto -> messageDocumentService
                        .resolveMediaDocumentType(messageDocumentDto.getContentType())
                        .isPresent());
        return onlyMedia ? MessageType.MEDIA : MessageType.FILE;
    }

    private void enrichWithDocuments(Message message, MessageDto messageDto) {
        var documents = messageDocumentService.createUnprocessedMessageDocuments(message, messageDto.getDocuments());
        message.getDocuments().clear();
        message.getDocuments().addAll(documents);
    }

    private void enrichChatWithLastMessage(Message message, Chat chat) {
        chat.setLastMessageId(message.getId());
    }

    private void enrichChatMemberWithLastReadMessage(Message message, ChatMember chatMember) {
        chatMember.setLastSeenMessageId(message.getId());
        chatMember.setLastSeenMessageAt(message.getProcessedAt());
    }

    private Message setMessageProcessedAndSave(Message message, List<MessageDocument> documents) {
        message.setDocuments(documents);
        if (documents.stream().allMatch(MessageDocument::getProcessed)) {
            message.setProcessedAt(ZonedDateTime.now());
            message.setProcessed(true);
        }
        var savedMessage = messageRepository.save(message);
        if (!savedMessage.getProcessed()) {
            return savedMessage;
        }
        var chat = savedMessage.getChat();
        var chatMember = ChatUtils.fetchChatMember(chat, savedMessage.getSender().getUserId());
        enrichChatMemberWithLastReadMessage(savedMessage, chatMember);
        enrichChatWithLastMessage(savedMessage, chat);
        var savedChat = chatService.save(chat);
        savedMessage.setChat(savedChat);
        return savedMessage;
    }
}
