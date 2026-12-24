package ust.servicetool.service.security.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.common.security.endpoint.annotation.UnsecuredEndpoint;
import ust.servicetool.common.services.validation.dto.ValidDto;
import ust.servicetool.service.security.domain.recovery.dto.PasswordRecoveryPasswordDto;
import ust.servicetool.service.security.domain.recovery.dto.PasswordRecoveryRequestDto;
import ust.servicetool.service.security.domain.recovery.dto.PasswordRecoveryTokenDto;
import ust.servicetool.service.security.domain.recovery.service.PasswordRecoveryService;

@RestController
@RequestMapping("/users/auth/password-recovery")
@RequiredArgsConstructor
@UnsecuredEndpoint
public class UserAuthPasswordRecoveryController {

    private final PasswordRecoveryService passwordRecoveryService;

    @GetMapping
    public ValidDto getRequestInfo(@ModelAttribute @Valid PasswordRecoveryTokenDto tokenDto) {
        var exists = passwordRecoveryService.existsActiveByToken(tokenDto.getToken());
        return ValidDto.of(exists);
    }

    @PostMapping
    public void createRequest(@RequestBody @Valid PasswordRecoveryRequestDto requestDto) {
        passwordRecoveryService.createAndSendToken(requestDto);
    }

    @PostMapping("/reset")
    public void setNewPassword(@RequestBody @Valid PasswordRecoveryPasswordDto passwordDto) {
        passwordRecoveryService.setNewPassword(passwordDto);
    }
}
