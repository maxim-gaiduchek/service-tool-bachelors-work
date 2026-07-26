package ust.servicetool.service.root.service;

import ust.servicetool.common.services.amqp.domain.security.dto.UserCredentialsDto;

public interface SecurityService {

    void sendCreateCredentials(UserCredentialsDto credentialsDto);

    void sendUpdateCredentials(UserCredentialsDto credentialsDto);
}
