package ust.servicetool.service.root.domain.avatar.dto;

import ust.servicetool.service.root.domain.avatar.AvatarItemDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class AvatarDto {

    private Long id;
    private List<AvatarItemDto> items;
}
