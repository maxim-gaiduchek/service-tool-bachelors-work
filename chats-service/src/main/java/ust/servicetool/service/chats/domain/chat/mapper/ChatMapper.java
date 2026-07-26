package ust.servicetool.service.chats.domain.chat.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.dto.UuidBaseInfoDto;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = DefaultMapperConfiguration.class)
public interface ChatMapper {

    @Mapping(target = "type", source = "type")
    Chat toEntity(ChatDto chatDto, ChatType type);

    @Mapping(target = "members", ignore = true)
    ChatDto toDto(Chat chat);

    UuidBaseInfoDto toBaseInfo(Chat chat);
}
