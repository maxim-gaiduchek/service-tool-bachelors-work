package ust.servicetool.service.root.service;

import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;

public interface SecurityService {

    void sendCreateCredentialsToQueue(UserCredentialsDto credentialsDto);

    void sendUpdateCredentialsToQueue(UserCredentialsDto credentialsDto);

    void createCredentials(UserCredentialsDto credentialsDto);

    void updateCredentials(UserCredentialsDto credentialsDto);

    void checkEmailAvailability(Long userId, String email);
}
