package ust.servicetool.common.security.service.impl;

import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.service.SecurityProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.security.Principal;

@Service
@RequiredArgsConstructor
@Profile("!local && !local_to_dev")
public class SecurityProviderImpl implements SecurityProvider {

    @Override
    public JwtAuthentication fetchUserAuth() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthentication jwtAuthentication) {
            return jwtAuthentication;
        }
        return null;
    }

    @Override
    public Long fetchUserId(Principal principal) {
        if (principal instanceof JwtAuthentication jwtAuthentication) {
            return jwtAuthentication.getUserId();
        }
        return null;
    }
}
