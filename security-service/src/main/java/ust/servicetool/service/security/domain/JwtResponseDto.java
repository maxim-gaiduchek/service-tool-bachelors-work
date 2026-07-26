package ust.servicetool.service.security.domain;

import ust.servicetool.common.security.constant.JwtTokensConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class JwtResponseDto {

    @Builder.Default
    private final String type = JwtTokensConstants.JWT_TOKEN_TYPE;
    private String accessToken;
    private String refreshToken;
    private Long userId;
}
