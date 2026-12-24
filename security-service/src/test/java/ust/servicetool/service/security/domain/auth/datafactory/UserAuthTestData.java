package ust.servicetool.service.security.domain.auth.datafactory;

import ust.servicetool.service.security.domain.auth.UserAuth;

public final class UserAuthTestData {

    private UserAuthTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static UserAuth createTestUserAuth(int index, boolean authEnabled) {
        return UserAuth.builder()
                .login("test-login-" + index)
                .email("test-" + index + "@example.com")
                .password(authEnabled ? "encoded-password-" + index : null)
                .userId((long) index + 1)
                .authEnabled(authEnabled)
                .build();
    }

    public static UserAuth createTestUserAuth(int index, boolean authEnabled, String encodedPassword) {
        var userAuth = createTestUserAuth(index, authEnabled);
        userAuth.setPassword(encodedPassword);
        return userAuth;
    }
}
