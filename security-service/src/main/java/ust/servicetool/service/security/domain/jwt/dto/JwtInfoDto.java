package ust.servicetool.service.security.domain.jwt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.security.constant.JwtTokensConstants;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class JwtInfoDto {

    @Builder.Default
    private final String type = JwtTokensConstants.JWT_TOKEN_TYPE;
    private String accessToken;
    private String refreshToken;
    private Long userId;
}
