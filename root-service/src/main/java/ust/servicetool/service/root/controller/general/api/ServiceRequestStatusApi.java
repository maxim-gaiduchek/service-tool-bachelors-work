package ust.servicetool.service.root.controller.general.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Service Request Statuses", description = "Service request status management Config")
@RequestMapping("/general/service-requests/statuses")
public interface ServiceRequestStatusApi {

    @Operation(summary = "Get service request status by ID")
    @ApiResponse(responseCode = "200", description = "Service request status found")
    @ApiResponse(
            responseCode = "404",
            description = "Service request status not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-MNFC-001",
                                "description": "Service request status with id {} does not exist",
                                "developerDescription": "Service request status with id 22 does not exist",
                                "timestamp": "2026-02-15T21:49:52.7547151Z",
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
    ServiceRequestStatusDto get(
            @Parameter(description = "Service request status ID", required = true, example = "1")
            @PathVariable Long id
    );

    /*@Operation(summary = "Get all service request statuses")
    @ApiResponse(
            responseCode = "200",
            description = "List of service request statuses",
            content = @Content(schema = @Schema(implementation = ServiceRequestStatusDto.class))
    )
    @GetMapping
    List<ServiceRequestStatusDto> getAll();*/

    @Operation(
            summary = "Create service request status",
            description = """
                    Creates new service request status.
                    
                    Validation rules:
                    - name must not be blank
                    - statusGroup must not be null
                    """
    )
    @ApiResponse(responseCode = "200", description = "Service request status created")
    @ApiResponse(
            responseCode = "400",
            description = "Validation error or duplicate name",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "400 BAD_REQUEST",
                                "code": "Config-VLD-001",
                                "description": "Invalid DTO",
                                "developerDescription": "Invalid DTO",
                                "timestamp": "2026-02-15T21:50:31.9066516Z",
                                "errors": {
                                    "statusGroup": [
                                        "Service request status's status group must not be null"
                                    ],
                                    "name": [
                                        "Service request status's name must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @PostMapping
    @RolesAllowed({"ADMIN"})
    ServiceRequestStatusDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Service request status data",
                    required = true
            )
            @RequestBody @Validated(CreateGroup.class) ServiceRequestStatusDto serviceRequestStatusDto
    );

    @Operation(summary = "Update service request status")
    @ApiResponse(
            responseCode = "200",
            description = "Service request status updated"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Validation error or duplicate name",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "400 BAD_REQUEST",
                                "code": "Config-VLD-001",
                                "description": "Invalid DTO",
                                "developerDescription": "Invalid DTO",
                                "timestamp": "2026-02-15T21:50:31.9066516Z",
                                "errors": {
                                    "statusGroup": [
                                        "Service request status's status group must not be null"
                                    ],
                                    "name": [
                                        "Service request status's name must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Service request status not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-MNFC-001",
                                "description": "Service request status with id {} does not exist",
                                "developerDescription": "Service request status with id 22 does not exist",
                                "timestamp": "2026-02-15T21:49:52.7547151Z",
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
    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    ServiceRequestStatusDto update(
            @Parameter(description = "Service request status ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated service request status data",
                    required = true
            )
            @RequestBody @Validated(UpdateGroup.class) ServiceRequestStatusDto serviceRequestStatusDto
    );

    @Operation(summary = "Delete service request status")
    @ApiResponse(responseCode = "200", description = "Service request status deleted")
    @ApiResponse(
            responseCode = "404",
            description = "Service request status not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-MNFC-001",
                                "description": "Service request status with id {} does not exist",
                                "developerDescription": "Service request status with id 22 does not exist",
                                "timestamp": "2026-02-15T21:49:52.7547151Z",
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
    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    void delete(
            @Parameter(description = "Service request status ID", required = true, example = "1")
            @PathVariable Long id
    );
}
