package ust.servicetool.service.chats.domain.chat.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.BaseEntityErrorParamDto;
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
public class ChatMemberErrorParamDto extends BaseEntityErrorParamDto {

    private Long userId;
    private UUID chatId;
}
