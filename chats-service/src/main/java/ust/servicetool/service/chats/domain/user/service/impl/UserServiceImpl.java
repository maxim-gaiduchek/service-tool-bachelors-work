package ust.servicetool.service.chats.domain.user.service.impl;

import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.service.chats.client.RootClient;
import ust.servicetool.service.chats.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final RootClient rootClient;

    @Override
    public UserBaseInfoCommonDto getById(Long id) {
        return rootClient.getUserById(id);
    }

    @Override
    public List<UserBaseInfoCommonDto> getAllByIds(Iterable<Long> ids) {
        return rootClient.getUsersByIds(ids);
    }
}
