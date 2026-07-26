package ust.servicetool.common.security.service.impl;

import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.Set;

@Service
@Profile("local || local_to_dev")
public class SecurityProviderLocalImpl implements SecurityProvider {

    @Override
    public JwtAuthentication fetchUserAuth() {
        return JwtAuthentication.builder()
                .userId(1L)
                .login("123")
                .roles(Set.of(Role.values()))
                .authenticated(true)
                .build();
    }

    @Override
    public Long fetchUserId(Principal principal) {
        return 1L;
    }
}
