package ust.servicetool.service.chats.domain.chat.strategy.type;

import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.dto.ChatMemberDto;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatExceptionCode;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatMemberExceptionCode;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMemberMapper;
import ust.servicetool.service.chats.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;
import ust.servicetool.service.chats.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ChatMembersFactory {

    private final UserService userService;
    private final ChatMemberMapper chatMemberMapper;
    private final MessageRepository messageRepository;
    private final ErrorParamMapper errorParamMapper;

    public Set<Long> fetchUserIds(List<ChatMemberDto> memberDtos) {
        return CollectionUtils.emptyIfNull(memberDtos).stream()
                .map(ChatMemberDto::getUser)
                .filter(Objects::nonNull)
                .map(UserBaseInfoCommonDto::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public void checkUsersExist(Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        var existingUsers = userService.getAllByIds(userIds).stream()
                .collect(Collectors.toMap(UserBaseInfoCommonDto::getId, Function.identity(), (a, b) -> a));
        userIds.forEach(userId -> {
            var user = existingUsers.get(userId);
            if (user == null) {
                throw new EntityNotFoundException(ChatMemberExceptionCode.CHAT_MEMBER_USER_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(userId));
            }
            if (Boolean.TRUE.equals(user.getDeleted())) {
                throw new StateConflictException(ChatMemberExceptionCode.CHAT_MEMBER_USER_IS_DELETED,
                        errorParamMapper.mapToParamDto(userId));
            }
        });
    }

    public void setMembers(Chat chat, Collection<Long> userIds) {
        var members = userIds.stream()
                .distinct()
                .map(userId -> chatMemberMapper.build(chat, userId))
                .toList();
        chat.getMembers().clear();
        chat.getMembers().addAll(members);
    }

    public void addMembers(Chat chat, Collection<Long> userIds) {
        var existingUserIds = chat.getMembers().stream()
                .map(ChatMember::getUserId)
                .collect(Collectors.toSet());
        var lastMessage = chat.getLastMessageId() == null
                ? null
                : messageRepository.findById(chat.getLastMessageId()).orElse(null);
        userIds.stream()
                .distinct()
                .filter(userId -> !existingUserIds.contains(userId))
                .map(userId -> chatMemberMapper.build(chat, userId))
                .forEach(member -> {
                    if (lastMessage != null) {
                        member.setLastSeenMessageId(lastMessage.getId());
                        member.setLastSeenMessageAt(lastMessage.getProcessedAt());
                    }
                    chat.getMembers().add(member);
                });
    }

    public void checkTitleIsNotSet(ChatDto chatDto, ChatType type) {
        if (StringUtils.isNotBlank(chatDto.getTitle())) {
            throw new ValidationException(ChatExceptionCode.CHAT_TITLE_CANNOT_BE_SET,
                    errorParamMapper.mapToParamDto(type));
        }
    }

    public void checkMembersAreNotSet(ChatDto chatDto, ChatType type) {
        if (CollectionUtils.isNotEmpty(chatDto.getMembers())) {
            throw new ValidationException(ChatExceptionCode.CHAT_MEMBERS_CANNOT_BE_ADDED,
                    errorParamMapper.mapToParamDto(type));
        }
    }
}
