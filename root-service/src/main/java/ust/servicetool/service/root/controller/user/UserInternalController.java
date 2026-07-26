package ust.servicetool.service.root.controller.user;

import ust.servicetool.common.security.endpoint.annotation.TechnicalEndpoint;
import ust.servicetool.service.root.domain.user.dto.UserDto;
import ust.servicetool.service.root.domain.user.mapper.UserMapper;
import ust.servicetool.service.root.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users/internal")
@RequiredArgsConstructor
@TechnicalEndpoint
public class UserInternalController {

    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/{id}")
    public UserDto get(@PathVariable Long id) {
        var user = userService.getByIdOrThrow(id);
        return userMapper.toDto(user);
    }

    @GetMapping
    public List<UserDto> getAll(@RequestParam List<Long> ids) {
        var users = userService.getAllByIdOrThrow(ids);
        return userMapper.toDtos(users);
    }
}
