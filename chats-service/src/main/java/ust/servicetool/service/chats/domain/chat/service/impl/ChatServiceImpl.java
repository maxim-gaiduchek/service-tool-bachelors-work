package ust.servicetool.service.chats.domain.chat.service.impl;

import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatExceptionCode;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import ust.servicetool.service.chats.domain.chat.service.ChatProducer;
import ust.servicetool.service.chats.domain.chat.service.ChatService;
import ust.servicetool.service.chats.domain.chat.strategy.type.ChatMembersFactory;
import ust.servicetool.service.chats.domain.chat.strategy.type.ChatTypeStrategy;
import ust.servicetool.service.chats.domain.chat.utils.ChatUtils;
import ust.servicetool.service.chats.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.chats.utils.TransactionUtils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatRepository chatRepository;
    private final ErrorParamMapper errorParamMapper;
    private final SecurityProvider securityProvider;
    private final ChatProducer chatProducer;
    private final ChatMembersFactory chatMembersFactory;
    private final List<ChatTypeStrategy> chatTypeStrategyList;

    private final Map<ChatType, ChatTypeStrategy> chatTypeStrategies = new EnumMap<>(ChatType.class);

    @PostConstruct
    private void init() {
        chatTypeStrategyList.forEach(strategy -> chatTypeStrategies.put(strategy.getType(), strategy));
    }

    @Override
    public Optional<Chat> findById(UUID id) {
        return chatRepository.findById(id);
    }

    @Override
    public Chat getByIdOrThrow(UUID id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ChatExceptionCode.CHAT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public Optional<Chat> findByServiceRequestId(Long serviceRequestId) {
        return chatRepository.findByServiceRequestId(serviceRequestId);
    }

    @Override
    public Chat getByServiceRequestIdOrThrow(Long serviceRequestId) {
        return findByServiceRequestId(serviceRequestId)
                .orElseThrow(() -> new EntityNotFoundException(ChatExceptionCode.SERVICE_REQUEST_CHAT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(serviceRequestId)));
    }

    @Override
    @Transactional
    public Chat joinServiceRequestChat(Long serviceRequestId, Long userId) {
        var chat = getByServiceRequestIdOrThrow(serviceRequestId);
        if (ChatUtils.fetchChatMemberOptional(chat, userId).isPresent()) {
            return chat;
        }
        chatMembersFactory.addMembers(chat, List.of(userId));
        var savedChat = chatRepository.save(chat);
        sendUpdateAfterCommit(savedChat.getId());
        return savedChat;
    }

    @Override
    public List<Chat> findAllByUserId(Long userId) {
        return chatRepository.findAllByMemberUserId(userId);
    }

    @Override
    public Chat save(Chat chat) {
        return chatRepository.save(chat);
    }

    @Override
    @Transactional
    public Chat create(ChatDto chatDto) {
        var creatorUserId = securityProvider.fetchUserId();
        var chat = chatTypeStrategies.get(chatDto.getType()).create(chatDto, creatorUserId);
        if (chat.getId() != null) {
            return chat;
        }
        var savedChat = chatRepository.save(chat);
        sendUpdateAfterCommit(savedChat.getId());
        return savedChat;
    }

    @Override
    @Transactional
    public Chat update(UUID id, ChatDto chatDto) {
        var chat = getByIdOrThrow(id);
        checkChatIsOpen(chat);
        chatTypeStrategies.get(chat.getType()).update(chat, chatDto);
        var savedChat = chatRepository.save(chat);
        sendUpdateAfterCommit(savedChat.getId());
        return savedChat;
    }

    @Override
    public void checkChatIsOpen(Chat chat) {
        if (Boolean.TRUE.equals(chat.getClosed())) {
            throw new StateConflictException(ChatExceptionCode.CHAT_IS_CLOSED,
                    errorParamMapper.mapToParamDto(chat.getId()));
        }
    }

    @Override
    @Transactional
    public void setLastMessageToPreviousMessage(UUID chatId, UUID messageId) {
        chatRepository.setLastMessageToPreviousMessage(chatId, messageId);
    }

    @Override
    @Transactional
    public void updateServiceRequestChatClosed(Long serviceRequestId, boolean closed) {
        findByServiceRequestId(serviceRequestId)
                .filter(chat -> !Boolean.valueOf(closed).equals(chat.getClosed()))
                .ifPresent(chat -> {
                    chat.setClosed(closed);
                    var savedChat = chatRepository.save(chat);
                    sendUpdateAfterCommit(savedChat.getId());
                });
    }

    @Override
    @Transactional
    public void processUserDeleted(Long userId) {
        findAllByUserId(userId).forEach(chat -> {
            if (ChatType.PERSONAL.equals(chat.getType()) && !Boolean.TRUE.equals(chat.getClosed())) {
                chat.setClosed(true);
                chatRepository.save(chat);
            }
            sendUpdateAfterCommit(chat.getId());
        });
    }

    private void sendUpdateAfterCommit(UUID chatId) {
        TransactionUtils.runAfterCommit(() -> chatProducer.sendUpdate(chatId));
    }
}
