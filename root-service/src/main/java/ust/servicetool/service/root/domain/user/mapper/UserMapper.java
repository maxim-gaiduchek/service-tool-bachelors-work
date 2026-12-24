package ust.servicetool.service.root.domain.user.mapper;

import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.avatar.service.AvatarService;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.dto.UserBaseInfoDto;
import ust.servicetool.service.root.domain.user.dto.UserDto;
import ust.servicetool.service.root.domain.user.dto.UserSettingsDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {AvatarService.class})
public interface UserMapper {

    @Mapping(target = "avatars", source = "id")
    UserDto toDto(User user);

    @Mapping(target = "avatars", source = "id")
    UserBaseInfoDto toBaseInfoDto(User user);

    List<UserDto> toDtos(List<User> users);

    UserUpdateDto toUserUpdateDto(User user);

    UserCredentialsDto buildCredentialsDto(Long userId, Boolean authEnabled, String login, String password,
                                           String email, Boolean sendMail, Boolean generatePassword);

    UserCredentialsDto buildCredentialsDto(Long userId, Boolean authEnabled, String login, String password,
                                           String email, Boolean generatePassword);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "middleName", source = "middleName")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phone", source = "phone")
    void update(@MappingTarget User user, UserSettingsDto userSettingsDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "authEnabled", source = "authEnabled")
    void updateAuthInfo(@MappingTarget User user, UserAuthUpdateDto userAuthUpdateDto);
}
