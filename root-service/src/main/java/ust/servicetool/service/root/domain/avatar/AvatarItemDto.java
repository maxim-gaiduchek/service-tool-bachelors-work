package ust.servicetool.service.root.domain.avatar;

import ust.servicetool.common.services.document.domain.document.dto.DocumentDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class AvatarItemDto {

    private Long id;
    private AvatarSize avatarSize;
    private DocumentDto document;
}
