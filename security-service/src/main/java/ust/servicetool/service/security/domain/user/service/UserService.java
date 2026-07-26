package ust.servicetool.service.security.domain.user.service;

import ust.servicetool.common.security.domain.user.dto.UserDto;

public interface UserService {

    UserDto getById(Long id);
}
