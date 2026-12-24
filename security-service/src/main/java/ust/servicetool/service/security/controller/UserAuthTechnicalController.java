package ust.servicetool.service.security.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.security.domain.user.validation.group.CreateUserAuthGroup;
import ust.servicetool.common.security.domain.user.validation.group.UpdateUserAuthGroup;
import ust.servicetool.common.security.endpoint.annotation.TechnicalEndpoint;
import ust.servicetool.service.security.domain.auth.dto.UserAuthDto;
import ust.servicetool.service.security.domain.auth.mapper.UserAuthMapper;
import ust.servicetool.service.security.domain.auth.service.UserAuthService;
import ust.servicetool.service.security.domain.auth.utils.UserAuthUtilsService;

@RestController
@RequestMapping("/users/auth")
@RequiredArgsConstructor
@TechnicalEndpoint
public class UserAuthTechnicalController {

    private final UserAuthService userAuthService;
    private final UserAuthMapper userAuthMapper;
    private final UserAuthUtilsService userAuthUtilsService;

    @PostMapping("/internal")
    public UserAuthDto create(@RequestBody @Validated(CreateUserAuthGroup.class) UserCredentialsDto credentialsDto) {
        var userAuth = userAuthService.create(credentialsDto);
        return userAuthMapper.toDto(userAuth);
    }

    @PutMapping("/internal")
    public UserAuthDto update(@RequestBody @Validated(UpdateUserAuthGroup.class) UserCredentialsDto credentialsDto) {
        var userAuth = userAuthService.update(credentialsDto);
        return userAuthMapper.toDto(userAuth);
    }

    @PostMapping("/internal/email-check")
    public void checkEmailAvailability(@RequestBody UserCredentialsDto credentialsDto) {
        userAuthUtilsService.checkEmailExistence(credentialsDto.getEmail(), credentialsDto.getUserId());
    }
}
