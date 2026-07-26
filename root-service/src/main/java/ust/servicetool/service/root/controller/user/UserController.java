package ust.servicetool.service.root.controller.user;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.controller.user.api.UserApi;
import ust.servicetool.service.root.domain.user.dto.UserDto;
import ust.servicetool.service.root.domain.user.dto.UserSettingsDto;
import ust.servicetool.service.root.domain.user.mapper.UserMapper;
import ust.servicetool.service.root.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController implements UserApi {

    private final UserService userService;
    private final UserMapper userMapper;

    @Override
    public UserDto get(Long id) {
        var user = userService.getByIdOrThrow(id);
        return userMapper.toDto(user);
    }

    @Override
    public UserDto updateCurrentRole(Long id, Role role) {
        var user = userService.updateCurrentRole(id, role);
        return userMapper.toDto(user);
    }

    @Override
    public UserDto updateSettings(Long id, UserSettingsDto userSettingsDto) {
        var user = userService.updateSettings(id, userSettingsDto);
        return userMapper.toDto(user);
    }
}
