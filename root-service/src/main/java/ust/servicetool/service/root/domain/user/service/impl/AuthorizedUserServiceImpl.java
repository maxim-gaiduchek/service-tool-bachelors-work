package ust.servicetool.service.root.domain.user.service.impl;

import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthorizedUserServiceImpl implements AuthorizedUserService {

    private final SecurityProvider securityProvider;
    private final UserService userService;

    @Override
    public User getAuthorizedUser() {
        var userId = securityProvider.fetchUserId();
        return userService.getByIdOrThrow(userId);
    }
}
