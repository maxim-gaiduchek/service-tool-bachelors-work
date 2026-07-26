package ust.servicetool.service.chats.domain.message.dto;

import ust.servicetool.common.services.domain.dto.UuidBaseInfoDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.chats.domain.chat.dto.ChatMemberDto;
import ust.servicetool.service.chats.domain.message.MessageActionType;
import ust.servicetool.service.chats.domain.message.MessageType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.ConvertGroup;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder(toBuilder = true)
public class MessageDto {

    @NotNull(message = "Message's id must not be null", groups = {IdRequiredGroup.class})
    private UUID id;
    private UUID temporaryId;
    @NotNull(message = "Message's chat must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private UuidBaseInfoDto chat;
    private ChatMemberDto sender;
    private MessageType type;
    private MessageActionType actionType;
    private String content;
    private List<String> images;
    private List<String> files;
    private ZonedDateTime createdAt;
    private ZonedDateTime editedAt;
    private Boolean seen;
    private Set<Long> seenBy;
}
