package ust.servicetool.service.security.controller.api;

import ust.servicetool.common.security.constant.JwtTokensConstants;
import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.service.security.domain.jwt.dto.JwtRequestDto;
import ust.servicetool.service.security.domain.jwt.dto.JwtResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Authentication", description = "Authentication and JWT management API")
@RequestMapping("/auth")
public interface AuthApi {

    @Operation(
            summary = "Login with username and password",
            description = "Returns JWT access and refresh tokens, sets HttpOnly refresh cookie."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Successfully logged in",
            content = @Content(
                    schema = @Schema(implementation = JwtResponseDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "type": "Bearer",
                                "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                                "refreshToken": "d1f8c8a4-0e02-4f95-81f2-2d84e78b9b22",
                                "userId": 1
                            }
                            """
                    )
            )
    )
    @ApiResponse(
            responseCode = "403",
            description = "Login or password is invalid",
            content = @Content(
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "403 FORBIDDEN",
                                "code": "SEC-AUTH-006",
                                "description": "Invalid login or password",
                                "developerDescription": "Invalid login or password",
                                "timestamp": "2026-02-15T22:43:02.0665611Z",
                                "params": []
                            }
                            """
                    )
            )
    )
    @PostMapping("/login")
    JwtResponseDto login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Login credentials", required = true)
            @Valid @RequestBody JwtRequestDto authRequest,
            HttpServletResponse httpResponse
    );

    @Operation(
            summary = "Refresh access token using refresh cookie",
            description = "Returns new JWT access and refresh tokens, updates HttpOnly refresh cookie."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Successfully refreshed JWT",
            content = @Content(schema = @Schema(implementation = JwtResponseDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "type": "Bearer",
                                "accessToken": "newAccessToken...",
                                "refreshToken": "newRefreshToken...",
                                "userId": 1
                            }
                            """))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Refresh token is missing, expired, or invalid",
            content = @Content(
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "403 FORBIDDEN",
                                "code": "SEC-AUTH-002",
                                "description": "JWT is expired",
                                "developerDescription": "JWT is expired",
                                "timestamp": "2026-02-15T22:43:02.0665611Z",
                                "params": []
                            }
                            """
                    )
            )
    )
    @GetMapping("/refresh")
    JwtResponseDto refresh(
            @CookieValue(name = JwtTokensConstants.JWT_REFRESH_TOKEN_NAME, required = false) String refreshToken,
            HttpServletResponse httpResponse
    );

    @Operation(
            summary = "Logout user",
            description = "Deletes the HttpOnly refresh cookie to invalidate refresh token."
    )
    @ApiResponse(responseCode = "200", description = "Successfully logged out")
    @PostMapping("/logout")
    void logout(HttpServletResponse httpResponse);
}
