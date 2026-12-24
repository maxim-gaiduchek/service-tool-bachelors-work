package ust.servicetool.service.chats.domain.chat.exception.dto.param;

import ust.servicetool.common.services.domain.error.dto.param.UuidBaseEntityErrorParamDto;
import ust.servicetool.service.chats.domain.chat.ChatType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ChatErrorParamDto extends UuidBaseEntityErrorParamDto {

    private String title;
    private ChatType type;
    private Long serviceRequestId;
    private Boolean closed;
}
