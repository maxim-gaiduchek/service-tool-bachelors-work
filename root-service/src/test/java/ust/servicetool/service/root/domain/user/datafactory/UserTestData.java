package ust.servicetool.service.root.domain.user.datafactory;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.User;

import java.util.EnumSet;
import java.util.Set;

public final class UserTestData {

    private UserTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static User createTestUser(int index, Set<Role> roles, Role currentRole) {
        return User.builder()
                .firstName("FirstName" + index)
                .lastName("LastName" + index)
                .middleName("MiddleName" + index)
                .sex(Sex.MALE)
                .email("user" + index + "@example.com")
                .phone("77700000" + index)
                .roles(roles == null ? EnumSet.noneOf(Role.class) : EnumSet.copyOf(roles))
                .currentRole(currentRole)
                .authEnabled(true)
                .build();
    }
}
