package ust.servicetool.service.chats.domain.user.service;

import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;

import java.util.List;

public interface UserService {

    UserBaseInfoCommonDto getById(Long id);

    List<UserBaseInfoCommonDto> getAllByIds(Iterable<Long> ids);
}
