package ust.servicetool.service.security.domain.service;

import ust.servicetool.service.security.domain.JwtRequestDto;
import ust.servicetool.service.security.domain.JwtResponseDto;

public interface AuthService {

    JwtResponseDto login(JwtRequestDto authRequest);

    JwtResponseDto refresh(String refreshToken);
}
