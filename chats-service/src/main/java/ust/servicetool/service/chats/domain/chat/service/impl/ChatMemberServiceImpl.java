package ust.servicetool.service.chats.domain.chat.service.impl;

import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatMemberExceptionCode;
import ust.servicetool.service.chats.domain.chat.repository.ChatMemberRepository;
import ust.servicetool.service.chats.domain.chat.service.ChatMemberService;
import ust.servicetool.service.chats.domain.exception.mapper.ErrorParamMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatMemberServiceImpl implements ChatMemberService {

    private final ChatMemberRepository chatMemberRepository;
    private final ErrorParamMapper errorParamMapper;

    @Override
    public Optional<ChatMember> findById(Long id) {
        return chatMemberRepository.findById(id);
    }

    @Override
    public ChatMember getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ChatMemberExceptionCode.CHAT_MEMBER_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public List<ChatMember> findAllByIds(Collection<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return List.of();
        }
        return chatMemberRepository.findAllById(ids);
    }

    @Override
    public List<ChatMember> findAllByChatIds(Collection<UUID> chatIds) {
        if (CollectionUtils.isEmpty(chatIds)) {
            return List.of();
        }
        return chatMemberRepository.findAllByChatIds(chatIds);
    }

    @Override
    public ChatMember save(ChatMember chatMember) {
        return chatMemberRepository.save(chatMember);
    }

    @Override
    @Transactional
    public void setLastSeenMessageToPreviousMessage(UUID chatId, UUID messageId) {
        chatMemberRepository.setLastSeenMessageToPreviousMessage(chatId, messageId);
    }
}
