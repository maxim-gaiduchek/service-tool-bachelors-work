package ust.servicetool.service.chats.domain.message.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMapper;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMemberMapper;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageActionType;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.dto.NotificationMessageDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {ChatMapper.class, ChatMemberMapper.class})
public interface MessageMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "chat", source = "chat")
    @Mapping(target = "sender", source = "sender")
    @Mapping(target = "type", source = "messageDto.type")
    Message toEntity(MessageDto messageDto, Chat chat, ChatMember sender);

    MessageDto toDto(Message message);

    NotificationMessageDto toNotificationDto(Message message, MessageActionType actionType);
}
