package ust.servicetool.service.chats.domain.chat.strategy.type;

import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatExceptionCode;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import ust.servicetool.service.chats.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.chats.domain.request.service.ServiceRequestService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class ServiceRequestChatTypeStrategy implements ChatTypeStrategy {

    private final ChatMembersFactory chatMembersFactory;
    private final ChatRepository chatRepository;
    private final ServiceRequestService serviceRequestService;
    private final ErrorParamMapper errorParamMapper;

    @Override
    public ChatType getType() {
        return ChatType.SERVICE_REQUEST;
    }

    @Override
    public Chat create(ChatDto chatDto, Long creatorUserId) {
        chatMembersFactory.checkTitleIsNotSet(chatDto, getType());
        var serviceRequestId = fetchServiceRequestId(chatDto);
        checkChatDoesNotExist(serviceRequestId);
        var additionalUserIds = chatMembersFactory.fetchUserIds(chatDto.getMembers());
        chatMembersFactory.checkUsersExist(additionalUserIds);
        var serviceRequestUsers = serviceRequestService.getAllUsersRelatedToServiceRequest(serviceRequestId);
        var serviceRequestUserIds = Stream.concat(
                        Stream.ofNullable(serviceRequestUsers.getCreatedByContactPerson()),
                        CollectionUtils.emptyIfNull(serviceRequestUsers.getServiceCoordinators()).stream()
                )
                .filter(Objects::nonNull)
                .map(UserBaseInfoCommonDto::getId);
        var chat = Chat.builder()
                .type(getType())
                .serviceRequestId(serviceRequestId)
                .closed(serviceRequestUsers.isClosed())
                .build();
        chatMembersFactory.setMembers(chat, Stream.concat(serviceRequestUserIds, additionalUserIds.stream()).toList());
        return chat;
    }

    @Override
    public void update(Chat chat, ChatDto chatDto) {
        chatMembersFactory.checkTitleIsNotSet(chatDto, getType());
        var userIds = chatMembersFactory.fetchUserIds(chatDto.getMembers());
        chatMembersFactory.checkUsersExist(userIds);
        chatMembersFactory.addMembers(chat, userIds);
    }

    private Long fetchServiceRequestId(ChatDto chatDto) {
        return Optional.ofNullable(chatDto.getServiceRequest())
                .map(ServiceRequestCommonDto::getId)
                .orElseThrow(() -> new ValidationException(ChatExceptionCode.SERVICE_REQUEST_IS_REQUIRED,
                        errorParamMapper.mapToParamDto(getType())));
    }

    private void checkChatDoesNotExist(Long serviceRequestId) {
        if (chatRepository.existsByServiceRequestId(serviceRequestId)) {
            throw new ValidationException(ChatExceptionCode.SERVICE_REQUEST_CHAT_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(serviceRequestId));
        }
    }
}
