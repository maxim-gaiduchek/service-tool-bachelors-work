package ust.servicetool.service.chats.domain.chat.dto;

import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.validation.group.CreateGroupChatGroup;
import ust.servicetool.service.chats.domain.chat.validation.group.CreateServiceRequestChatGroup;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
@Builder
public class ChatDto {

    @NotNull(message = "Chat's id must not be null", groups = {IdRequiredGroup.class})
    private UUID id;
    @NotBlank(message = "Chat's title must not be null", groups = {CreateGroupChatGroup.class})
    private String title;
    private ChatType type;
    @NotNull(message = "Chat's service request must not be null", groups = {CreateServiceRequestChatGroup.class})
    @ConvertGroup(from = CreateServiceRequestChatGroup.class, to = IdRequiredGroup.class)
    @Valid
    private ServiceRequestCommonDto serviceRequest;
    @NotEmpty(message = "Chat's members must not be empty", groups = {CreateGroupChatGroup.class})
    @Valid
    private List<ChatMemberDto> members;
    private Boolean closed;
    private MessageDto lastMessage;
    private Long unread;
    private ZonedDateTime createdAt;
}
