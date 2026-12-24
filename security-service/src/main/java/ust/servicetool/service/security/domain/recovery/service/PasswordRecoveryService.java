package ust.servicetool.service.security.domain.recovery.service;

import ust.servicetool.service.security.domain.recovery.dto.PasswordRecoveryPasswordDto;
import ust.servicetool.service.security.domain.recovery.dto.PasswordRecoveryRequestDto;

public interface PasswordRecoveryService {

    boolean existsActiveByToken(String token);

    void createAndSendToken(PasswordRecoveryRequestDto requestDto);

    void setNewPassword(PasswordRecoveryPasswordDto passwordDto);
}
