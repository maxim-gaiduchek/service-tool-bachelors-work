package ust.servicetool.service.chats.domain.chat.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.dto.ChatMemberDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Map;

@Mapper(config = DefaultMapperConfiguration.class)
public interface ChatMemberMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "chat", source = "chat")
    @Mapping(target = "userId", source = "userId")
    ChatMember build(Chat chat, Long userId);

    @Mapping(target = "user.id", source = "userId")
    ChatMemberDto toDto(ChatMember chatMember);

    @Mapping(target = "id", source = "chatMember.id")
    @Mapping(target = "user", source = "user")
    ChatMemberDto toDto(ChatMember chatMember, UserBaseInfoCommonDto user);

    default List<ChatMemberDto> toDtos(List<ChatMember> chatMembers, @Context Map<Long, UserBaseInfoCommonDto> usersMap) {
        if (chatMembers == null || usersMap == null) {
            return null;
        }
        return chatMembers.stream()
                .map(chatMember -> toDto(chatMember, usersMap.get(chatMember.getUserId())))
                .toList();
    }
}
