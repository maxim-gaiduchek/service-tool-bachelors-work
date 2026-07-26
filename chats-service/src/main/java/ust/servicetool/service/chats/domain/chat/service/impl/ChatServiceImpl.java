package ust.servicetool.service.chats.domain.chat.service.impl;

import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.dto.ChatMemberDto;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatExceptionCode;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMapper;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMemberMapper;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import ust.servicetool.service.chats.domain.chat.service.ChatService;
import ust.servicetool.service.chats.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.chats.domain.request.service.ServiceRequestService;
import ust.servicetool.service.chats.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatRepository chatRepository;
    private final ErrorParamMapper errorParamMapper;
    private final ChatMapper chatMapper;
    private final UserService userService;
    private final ChatMemberMapper chatMemberMapper;
    private final ServiceRequestService serviceRequestService;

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
    public List<Chat> findAllByUserId(Long userId) {
        return chatRepository.findAllByMemberUserId(userId);
    }

    @Override
    public Chat save(Chat chat) {
        return chatRepository.save(chat);
    }

    @Override
    public Chat createGroup(ChatDto chatDto) {
        var chatMemberUserIds = fetchChatMemberUserIds(chatDto.getMembers());
        var chat = chatMapper.toEntity(chatDto, ChatType.GROUP);
        enrichWithMembers(chat, chatMemberUserIds);
        return chatRepository.save(chat);
    }

    @Override
    public Chat createByServiceRequest(ChatDto chatDto) {
        checkServiceRequestChatCreationPossibility(chatDto);
        var chat = chatMapper.toEntity(chatDto, ChatType.SERVICE_REQUEST);
        enrichWithServiceRequestAndMembers(chat, chatDto.getServiceRequest().getId());
        chat.setClosed(false);
        return chatRepository.save(chat);
    }

    private void checkServiceRequestChatCreationPossibility(ChatDto chatDto) {
        var serviceRequestId = chatDto.getServiceRequest().getId();
        if (chatRepository.existsByServiceRequestId(serviceRequestId)) {
            throw new ValidationException(ChatExceptionCode.SERVICE_REQUEST_CHAT_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(serviceRequestId));
        }
    }

    private Set<Long> fetchChatMemberUserIds(List<ChatMemberDto> chatMemberDtos) {
        return chatMemberDtos.stream()
                .map(ChatMemberDto::getUser)
                .map(UserBaseInfoCommonDto::getId)
                .collect(Collectors.toSet());
    }

    private void enrichWithMembers(Chat chat, Set<Long> chatMemberUserIds) {
        var members = userService.getAllByIds(chatMemberUserIds).stream()
                .map(user -> chatMemberMapper.build(chat, user.getId()))
                .toList();
        chat.getMembers().clear();
        chat.getMembers().addAll(members);
    }

    private void enrichWithServiceRequestAndMembers(Chat chat, Long serviceRequestId) {
        var serviceRequestUsers = serviceRequestService.getAllUsersRelatedToServiceRequest(serviceRequestId);
        var serviceRequest = serviceRequestUsers.getServiceRequest();
        var members = Stream.concat(
                        Stream.of(serviceRequestUsers.getCreatedByContactPerson()),
                        CollectionUtils.emptyIfNull(serviceRequestUsers.getServiceCoordinators()).stream()
                )
                .map(UserBaseInfoCommonDto::getId)
                .map(userId -> chatMemberMapper.build(chat, userId))
                .toList();
        chat.setServiceRequestId(serviceRequest.getId());
        chat.getMembers().clear();
        chat.getMembers().addAll(members);
    }

    @Override
    @Transactional
    public void setLastReadMessageToPreLastRead(UUID chatId, UUID messageId) {
        chatRepository.setLastReadMessageToPreLastRead(chatId, messageId);
    }

    @Override
    public void updateServiceRequestChatClosed(Long serviceRequestId, boolean closed) {
        findByServiceRequestId(serviceRequestId)
                .ifPresent(chat -> {
                    chat.setClosed(closed);
                    chatRepository.save(chat);
                });
    }
}
