package ust.servicetool.service.security.domain.user.service.impl;

import ust.servicetool.common.security.domain.user.dto.UserDto;
import ust.servicetool.service.security.client.RootClient;
import ust.servicetool.service.security.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final RootClient rootClient;

    @Override
    public UserDto getById(Long id) {
        return rootClient.getUserById(id);
    }
}
