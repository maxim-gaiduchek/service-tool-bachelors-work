package ust.servicetool.service.chats.domain.chat.dto;

import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.validation.group.CreateServiceRequestChatGroup;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.ConvertGroup;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder(toBuilder = true)
public class ChatDto {

    @NotNull(message = "Chat's id must not be null", groups = {IdRequiredGroup.class})
    private UUID id;
    @Size(max = 255, message = "Chat's title must not be longer than 255 characters",
            groups = {CreateGroup.class, UpdateGroup.class})
    private String title;
    @NotNull(message = "Chat's type must not be null", groups = {CreateGroup.class})
    private ChatType type;
    @NotNull(message = "Chat's service request must not be null", groups = {CreateServiceRequestChatGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = CreateServiceRequestChatGroup.class, to = IdRequiredGroup.class)
    @Valid
    private ServiceRequestCommonDto serviceRequest;
    @Valid
    private List<ChatMemberDto> members;
    private Boolean closed;
    private MessageDto lastMessage;
    private Long unread;
    private ZonedDateTime createdAt;
}
