package ust.servicetool.service.security.domain.service;

import ust.servicetool.service.security.domain.jwt.dto.JwtInfoDto;
import ust.servicetool.service.security.domain.jwt.dto.JwtRequestDto;

public interface AuthService {

    JwtInfoDto login(JwtRequestDto authRequest, String oldRefreshToken);

    JwtInfoDto refresh(String refreshToken);

    void logout(String refreshToken);

    void logoutAll(Long userId);
}
