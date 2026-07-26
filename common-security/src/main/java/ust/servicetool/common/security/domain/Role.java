package ust.servicetool.common.security.domain;

import org.springframework.security.core.GrantedAuthority;

import java.util.EnumSet;
import java.util.Set;

public enum Role implements GrantedAuthority {

    ROLE_ADMIN,
    ROLE_SERVICE_COORDINATOR,
    ROLE_SERVICE_MANAGER,
    ROLE_COMPANY_CONTACT_PERSON,
    ;

    public static final Set<Role> WORKER_ROLES = EnumSet.of(ROLE_ADMIN, ROLE_SERVICE_COORDINATOR, ROLE_SERVICE_MANAGER);

    private final String value = name();

    @Override
    public String getAuthority() {
        return value;
    }
}
