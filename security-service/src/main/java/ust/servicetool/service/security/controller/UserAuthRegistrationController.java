package ust.servicetool.service.security.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.common.security.endpoint.annotation.UnsecuredEndpoint;
import ust.servicetool.service.security.domain.registration.dto.UserRegistrationDto;
import ust.servicetool.service.security.domain.registration.dto.UserRegistrationUserInfoDto;
import ust.servicetool.service.security.domain.registration.mapper.UserRegistrationTokenMapper;
import ust.servicetool.service.security.domain.registration.service.UserRegistrationService;
import ust.servicetool.service.security.domain.registration.validation.group.RegisterUserGroup;
import ust.servicetool.service.security.domain.registration.validation.group.RegistrationInfoFetchGroup;

@RestController
@RequestMapping("/users/auth/registration")
@RequiredArgsConstructor
@UnsecuredEndpoint
public class UserAuthRegistrationController {

    private final UserRegistrationService userRegistrationService;
    private final UserRegistrationTokenMapper userRegistrationTokenMapper;

    @GetMapping
    public UserRegistrationUserInfoDto getRegistrationInfo(
            @ModelAttribute @Validated(RegistrationInfoFetchGroup.class) UserRegistrationDto userRegistrationDto) {
        var registrationToken = userRegistrationService.getActiveByTokenOrThrow(userRegistrationDto.getToken());
        return userRegistrationTokenMapper.toUserInfoDto(registrationToken);
    }

    @PostMapping
    public void registerUser(@RequestBody @Validated(RegisterUserGroup.class) UserRegistrationDto userRegistrationDto) {
        userRegistrationService.registerUser(userRegistrationDto);
    }
}
