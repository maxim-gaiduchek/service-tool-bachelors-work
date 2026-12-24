package ust.servicetool.service.security.domain.user.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ust.servicetool.common.security.domain.user.dto.UserDto;
import ust.servicetool.service.security.client.RootClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private RootClient rootClient;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void getById_shouldReturnUser_whenUserExists() {
        var id = 1L;
        var userDto = UserDto.builder()
                .id(id)
                .build();
        when(rootClient.getUserById(id)).thenReturn(userDto);

        var result = userService.getById(id);

        assertThat(result).isEqualTo(userDto);
        verify(rootClient).getUserById(id);
    }
}
