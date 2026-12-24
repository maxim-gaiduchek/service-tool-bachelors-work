package ust.servicetool.service.security.domain.user.datafactory;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.user.dto.UserDto;

import java.util.Set;

public final class UserTestData {

    private UserTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static UserDto createTestUserDto(Long id, Set<Role> roles) {
        return UserDto.builder()
                .id(id)
                .roles(roles)
                .build();
    }
}
