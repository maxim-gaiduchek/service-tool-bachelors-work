package ust.servicetool.service.root.domain.avatar.mapper;

import ust.servicetool.service.root.domain.avatar.Avatar;
import ust.servicetool.service.root.domain.avatar.dto.AvatarDto;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {AvatarItemMapper.class})
public interface AvatarMapper {

    AvatarDto toDto(Avatar avatar);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Avatar build(User user);
}
