package ust.servicetool.service.chats.domain.message.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMapper;
import ust.servicetool.service.chats.domain.chat.mapper.ChatMemberMapper;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageActionType;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.dto.NotificationMessageDto;

import java.util.UUID;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {ChatMapper.class, ChatMemberMapper.class})
public interface MessageMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "editedAt", ignore = true)
    @Mapping(target = "processedAt", ignore = true)
    @Mapping(target = "processed", ignore = true)
    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "chat", source = "chat")
    @Mapping(target = "sender", source = "sender")
    @Mapping(target = "type", source = "messageDto.type")
    Message toEntity(MessageDto messageDto, Chat chat, ChatMember sender);

    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "sender", ignore = true)
    MessageDto toDto(Message message);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "messageId")
    @Mapping(target = "chat.id", source = "chatId")
    @Mapping(target = "actionType", source = "actionType")
    MessageDto toDto(UUID messageId, UUID chatId, MessageActionType actionType);

    NotificationMessageDto toNotificationDto(Message message, MessageActionType actionType);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "messageId")
    @Mapping(target = "chat.id", source = "chatId")
    @Mapping(target = "actionType", source = "actionType")
    NotificationMessageDto toNotificationDto(UUID messageId, UUID chatId, MessageActionType actionType);
}
