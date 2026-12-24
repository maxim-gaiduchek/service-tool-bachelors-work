package ust.servicetool.service.chats.domain.message.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.UuidBaseEntityErrorParamDto;
import ust.servicetool.service.chats.domain.message.MessageType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class MessageErrorParamDto extends UuidBaseEntityErrorParamDto {

    private UUID chatId;
    private MessageType type;
    private Boolean processed;
    private Boolean deleted;
}
