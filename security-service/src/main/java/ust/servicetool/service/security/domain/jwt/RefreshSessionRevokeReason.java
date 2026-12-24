package ust.servicetool.service.security.domain.jwt;

public enum RefreshSessionRevokeReason {

    RELOGIN,
    LOGOUT,
    LOGOUT_ALL,
    PASSWORD_RECOVERED,
    USER_REGISTERED,
    USER_AUTH_DISABLED,
    USER_DELETED,
    TOKEN_REUSE,
    ADMIN_ACTION,
    OTHER,
}
