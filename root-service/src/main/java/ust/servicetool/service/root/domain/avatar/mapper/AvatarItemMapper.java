package ust.servicetool.service.root.domain.avatar.mapper;

import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.mapper.DocumentMapper;
import ust.servicetool.service.root.domain.avatar.Avatar;
import ust.servicetool.service.root.domain.avatar.AvatarItem;
import ust.servicetool.service.root.domain.avatar.AvatarItemDto;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {DocumentMapper.class})
public interface AvatarItemMapper {

    AvatarItemDto toDto(AvatarItem avatarItem);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    AvatarItem build(Avatar avatar, AvatarSize avatarSize, Document document);
}
