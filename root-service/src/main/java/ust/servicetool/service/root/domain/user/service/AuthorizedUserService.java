package ust.servicetool.service.root.domain.user.service;

import ust.servicetool.service.root.domain.user.User;

import java.util.Optional;

public interface AuthorizedUserService {

    User getAuthorizedUser();

    Optional<User> findAuthorizedUser();
}
