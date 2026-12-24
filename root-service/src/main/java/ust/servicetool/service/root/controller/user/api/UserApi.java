package ust.servicetool.service.root.controller.user.api;

import jakarta.validation.Valid;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.service.root.domain.user.dto.UserDto;
import ust.servicetool.service.root.domain.user.dto.UserSettingsDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Users", description = "User management API")
@RequestMapping("/users")
public interface UserApi {

    @Operation(
            summary = "Get user by ID",
            description = "Returns user details by user ID"
    )
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-USER-001",
                                "description": "User with id {} does not exist",
                                "developerDescription": "User with id 22 does not exist",
                                "timestamp": "2026-02-15T13:51:08.9963134Z",
                                "params": [
                                    {
                                        "entityClass": "LONG",
                                        "entityType": "VALUE",
                                        "index": 0,
                                        "value": "22"
                                    }
                                ]
                            }
                            """)
            )
    )
    @GetMapping("/{id}")
    // TODO security
    UserDto get(
            @Parameter(description = "User ID", example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Update current user role",
            description = """
                    Updates currently active role of the user.
                    
                    Business rules:
                    - Role must already be granted to the user.
                    - If the role is not granted to the user → 400 BAD_REQUEST.
                    - If user does not exist → 404 NOT_FOUND.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Role successfully updated",
            content = @Content(schema = @Schema(implementation = UserDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Role was not granted to the user",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "400 BAD_REQUEST",
                                "code": "ROOT-USER-003",
                                "description": "User {} cannot change current role to {} because the user has not been granted this role",
                                "developerDescription": "User with id 1 cannot change current role to ROLE_SERVICE_MANAGER because the user has not been granted this role",
                                "timestamp": "2026-02-15T13:42:42.2316487Z",
                                "params": [
                                    {
                                        "entityType": "VALUE",
                                        "firstName": "Max",
                                        "id": 1,
                                        "index": 0,
                                        "lastName": "Gaidumax",
                                        "middleName": "Андрійович"
                                    },
                                    {
                                        "entityClass": "ROLE",
                                        "entityType": "VALUE",
                                        "index": 1,
                                        "value": "ROLE_SERVICE_MANAGER"
                                    }
                                ]
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-USER-001",
                                "description": "User with id {} does not exist",
                                "developerDescription": "User with id 22 does not exist",
                                "timestamp": "2026-02-15T13:51:08.9963134Z",
                                "params": [
                                    {
                                        "entityClass": "LONG",
                                        "entityType": "VALUE",
                                        "index": 0,
                                        "value": "22"
                                    }
                                ]
                            }
                            """)
            )
    )
    @PutMapping("/{id}/current-role")
    @PreAuthorize("@accessService.isAuthenticatedUserId(#id) or hasRole('ADMIN')")
    UserDto updateCurrentRole(
            @Parameter(description = "User ID", example = "1")
            @PathVariable Long id,

            @Parameter(description = "New role (must be already granted to the user)",
                    example = "ROLE_ADMIN")
            @ModelAttribute Role role
    );

    // TODO documentation
    @PutMapping("/{id}/settings")
    @PreAuthorize("@accessService.isAuthenticatedUserId(#id) or hasRole('ADMIN')")
    UserDto updateSettings(@PathVariable Long id, @RequestBody @Valid UserSettingsDto userSettingsDto);
}
