package ust.servicetool.service.chats.domain.exception.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.error.mapper.AbstractErrorParamMapper;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.exception.dto.param.ChatErrorParamDto;
import ust.servicetool.service.chats.domain.chat.exception.dto.param.ChatMemberErrorParamDto;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.exception.dto.param.MessageErrorParamDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = DefaultMapperConfiguration.class)
public abstract class ErrorParamMapper extends AbstractErrorParamMapper {

    @Override
    protected void beforeInit() {
        register(Chat.class, this::mapChatToParamDto);
        register(ChatMember.class, this::mapChatMemberToParamDto);
        register(Message.class, this::mapMessageToParamDto);
    }

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "type", source = "type")
    @Mapping(target = "serviceRequestId", source = "serviceRequestId")
    @Mapping(target = "closed", source = "closed")
    protected abstract ChatErrorParamDto mapChatToParamDto(Chat chat);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "chatId", source = "chat.id")
    protected abstract ChatMemberErrorParamDto mapChatMemberToParamDto(ChatMember chatMember);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "chatId", source = "chat.id")
    @Mapping(target = "type", source = "type")
    @Mapping(target = "processed", source = "processed")
    @Mapping(target = "deleted", source = "deleted")
    protected abstract MessageErrorParamDto mapMessageToParamDto(Message message);
}
