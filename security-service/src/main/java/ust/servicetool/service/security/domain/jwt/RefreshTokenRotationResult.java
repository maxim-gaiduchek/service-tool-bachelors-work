package ust.servicetool.service.security.domain.jwt;

public record RefreshTokenRotationResult(
        RefreshToken refreshToken,
        Status status
) {

    public enum Status {
        ROTATED,
        TOKEN_REUSED,
        INVALID
    }
}
