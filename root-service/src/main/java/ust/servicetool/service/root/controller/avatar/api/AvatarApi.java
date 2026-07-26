package ust.servicetool.service.root.controller.avatar.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.service.root.domain.avatar.dto.AvatarDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Avatars", description = "User avatar management API")
@RequestMapping("/users/{userId}/avatars")
public interface AvatarApi {

    @Operation(
            summary = "Upload user avatar",
            description = """
                    Uploads avatar image for a user.
                    
                    - Existing avatar will be replaced
                    - Image will be resized to predefined sizes
                    - Stored in S3 (MinIO)
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Avatar uploaded successfully"
    )
    @ApiResponse(
            responseCode = "500",
            description = "Invalid file or upload error",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "400 BAD_REQUEST",
                                "code": "ROOT-AVT-001",
                                "description": "Cannot upload avatar image",
                                "developerDescription": "Cannot upload avatar image",
                                "timestamp": "2026-02-15T15:03:59.8941187Z"
                            }
                            """)
            )
    )
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@accessService.isAuthenticatedUserId(#userId) or hasRole('ADMIN')")
    AvatarDto create(
            @Parameter(description = "User ID", required = true, example = "1")
            @PathVariable Long userId,

            @RequestBody(
                    description = "Avatar image file",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(type = "object",
                                    requiredProperties = {"file"}
                            ),
                            encoding = @Encoding(name = "file", contentType = "image/*")
                    )
            )
            @RequestPart("file") MultipartFile file
    );

    @Operation(
            summary = "Delete user avatar",
            description = "Deletes avatar of a user."
    )
    @ApiResponse(responseCode = "200", description = "Avatar deleted successfully")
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
                                "developerDescription": "User with id 2 does not exist",
                                "timestamp": "2026-02-15T15:02:36.5220049Z",
                                "params": [
                                    {
                                        "entityClass": "LONG",
                                        "entityType": "VALUE",
                                        "index": 0,
                                        "value": "2"
                                    }
                                ]
                            }
                            """)
            )
    )
    @DeleteMapping
    @PreAuthorize("@accessService.isAuthenticatedUserId(#userId) or hasRole('ADMIN')")
    void delete(
            @Parameter(description = "User ID", required = true, example = "1")
            @PathVariable Long userId
    );
}
