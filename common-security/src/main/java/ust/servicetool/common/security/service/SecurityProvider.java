package ust.servicetool.common.security.service;

import ust.servicetool.common.security.authentication.JwtAuthentication;

import java.security.Principal;

public interface SecurityProvider {

    JwtAuthentication fetchUserAuth();

    default Long fetchUserId() {
        var auth = fetchUserAuth();
        if (auth != null) {
            return auth.getUserId();
        }
        return null;
    }

    Long fetchUserId(Principal principal);
}
