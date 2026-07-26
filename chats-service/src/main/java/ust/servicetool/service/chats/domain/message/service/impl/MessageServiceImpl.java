package ust.servicetool.service.chats.domain.message.service.impl;

import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.domain.UuidBaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatHistoryType;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.service.ChatMemberService;
import ust.servicetool.service.chats.domain.chat.service.ChatService;
import ust.servicetool.service.chats.domain.chat.utils.ChatUtils;
import ust.servicetool.service.chats.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageType;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.exception.code.MessageExceptionCode;
import ust.servicetool.service.chats.domain.message.mapper.MessageMapper;
import ust.servicetool.service.chats.domain.message.projection.ChatUnreadCountProjection;
import ust.servicetool.service.chats.domain.message.projection.MessageSeenByProjection;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.domain.message.strategy.history.ChatHistoryStrategy;
import ust.servicetool.service.chats.domain.message.strategy.history.CurrentChatHistoryStrategy;
import ust.servicetool.service.chats.domain.message.strategy.history.NewerChatHistoryStrategy;
import ust.servicetool.service.chats.domain.message.strategy.history.OlderChatHistoryStrategy;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final MessageMapper messageMapper;
    private final ErrorParamMapper errorParamMapper;
    private final ChatService chatService;
    private final SecurityProvider securityProvider;
    private final ChatMemberService chatMemberService;

    private final Map<ChatHistoryType, ChatHistoryStrategy> chatHistoryStrategies = new EnumMap<>(ChatHistoryType.class);
    private final CurrentChatHistoryStrategy currentChatHistoryStrategy;
    private final OlderChatHistoryStrategy olderChatHistoryStrategy;
    private final NewerChatHistoryStrategy newerChatHistoryStrategy;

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
        var chat = chatService.getByIdOrThrow(chatId);
        var strategy = chatHistoryStrategies.get(historyType);
        var userId = securityProvider.fetchUserId();
        return strategy.getHistory(chat, offset, userId);
    }

    @Override
    public Map<UUID, Long> getUnreadCountsByChatIdsAndUserId(Collection<UUID> chatIds, Long userId) {
        if (userId == null) {
            return Map.of();
        }
        return messageRepository.countUnreadByChatIdsAndUserId(chatIds, userId).stream()
                .collect(Collectors.toMap(ChatUnreadCountProjection::getChatId, ChatUnreadCountProjection::getUnreadCount));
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
        normalizeContent(messageDto);
        var chat = chatService.getByIdOrThrow(messageDto.getChat().getId());
        var chatMember = ChatUtils.fetchChatMember(chat, senderUserId);
        var message = messageMapper.toEntity(messageDto, chat, chatMember);
        enrichWithDocumentsInfo(message, messageDto);
        message.setType(MessageType.TEXT); // TODO resolve when documents will be released
        message.setDeleted(false);
        var savedMessage = save(message);
        /*if (savedMessage.getProcessed()) {
            enrichChatMemberWithLastReadMessage(message, chat, userId);
        }
        messageDocumentService.enrichMessageDocumentsWithLinks(savedMessage);*/
        enrichChatWithLastReadMessage(message, chat);
        enrichChatMemberWithLastReadMessage(message, chatMember);
        var savedChat = chatService.save(chat);
        savedMessage.setChat(savedChat);
        return savedMessage;
    }

    @Override
    @Transactional
    public Message updateSeenBy(MessageDto messageDto, Long seenByUserId) {
        var message = getByIdOrThrow(messageDto.getId());
        checkMessageUpdatePossibility(message);
        var chat = message.getChat();
        var chatMember = ChatUtils.fetchChatMember(chat, seenByUserId);
        enrichChatMemberWithLastReadMessage(message, chatMember);
        chatMemberService.save(chatMember);
        return message;
    }

    @Override
    public Message edit(MessageDto messageDto) {
        var message = getByIdOrThrow(messageDto.getId());
        checkMessageUpdatePossibility(message);
        checkMessageContentIsEmpty(messageDto);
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
    public void delete(UUID id) {
        var message = getByIdOrThrow(id);
        checkMessageUpdatePossibility(message);
        var chatId = message.getChat().getId();
        var messageId = message.getId();
        // messageDocumentService.deleteMessageDocuments(message);
        chatService.setLastReadMessageToPreLastRead(chatId, messageId);
        chatMemberService.setLastReadMessageToPreLastRead(chatId, messageId);
        messageRepository.delete(message);
    }

    private void checkMessageContentIsEmpty(MessageDto messageDto) {
        if (isContentEmpty(messageDto)) {
            throw new ValidationException(MessageExceptionCode.MESSAGE_CONTENT_IS_EMPTY);
        }
    }

    private void checkMessageUpdatePossibility(Message message) {
        if (!message.getProcessed()) {
            throw new ValidationException(MessageExceptionCode.MESSAGE_IS_NOT_PROCESSED,
                    errorParamMapper.mapToParamDto(message.getId()));
        }
    }

    private boolean isContentEmpty(MessageDto messageDto) {
        return StringUtils.isBlank(messageDto.getContent()) /*&&
               CollectionUtils.isEmpty(messageDto.getPhotos()) &&
               CollectionUtils.isEmpty(messageDto.getFiles())*/;
    }

    private void normalizeContent(MessageDto messageDto) {
        if (messageDto.getContent() != null) {
            messageDto.setContent(messageDto.getContent().trim());
        }
    }

    private void enrichWithDocumentsInfo(Message message, MessageDto messageDto) {
        var uploaded = CollectionUtils.isEmpty(messageDto.getImages()) &&
                       CollectionUtils.isEmpty(messageDto.getFiles());
        message.setProcessed(uploaded); // TODO change it when images will be released
        if (!uploaded) {
            // messageDocumentService.enrichMessageWithDocuments(message, messageDto);
        }
    }

    private void enrichChatWithLastReadMessage(Message message, Chat chat) {
        chat.setLastMessageId(message.getId());
    }

    private void enrichChatMemberWithLastReadMessage(Message message, ChatMember chatMember) {
        chatMember.setLastSeenMessageId(message.getId());
        chatMember.setLastSeenMessageAt(message.getCreatedAt());
    }
}
