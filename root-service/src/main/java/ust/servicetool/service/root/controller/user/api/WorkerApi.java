package ust.servicetool.service.root.controller.user.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.service.root.domain.user.dto.CreateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UpdateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchRequestDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchResultDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Workers", description = "Worker management Config")
@RequestMapping("/workers")
public interface WorkerApi {

    @Operation(summary = "Get worker by ID")
    @ApiResponse(responseCode = "200", description = "Worker found")
    @ApiResponse(
            responseCode = "404",
            description = "Worker not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-WORK-001",
                                "description": "Worker with id {} does not exist",
                                "developerDescription": "Worker with id 2 does not exist",
                                "timestamp": "2026-02-15T22:09:36.2258612Z",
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
    @GetMapping("/{id}")
        // TODO security
    WorkerDto get(
            @Parameter(description = "Worker ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Search workers",
            description = "Returns paginated workers list."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Workers search result"
    )
    @Parameter(name = "ids", in = ParameterIn.QUERY, description = "Filter by worker IDs", example = "1,2")
    @Parameter(name = "sexes", in = ParameterIn.QUERY, description = "Filter by sexes", example = "MALE,FEMALE")
    @Parameter(name = "email", in = ParameterIn.QUERY, description = "Filter by email like", example = "john@")
    @Parameter(name = "phone", in = ParameterIn.QUERY, description = "Filter by phone like", example = "+420")
    @Parameter(name = "deleted", in = ParameterIn.QUERY, description = "Filter by deletion flag. false by default, empty for all", example = "false")
    @Parameter(name = "regionIds", in = ParameterIn.QUERY, description = "Filter by region IDs", example = "1,2")
    @Parameter(name = "roles", in = ParameterIn.QUERY, description = "Filter by roles", example = "ROLE_ADMIN,ROLE_SERVICE_COORDINATOR")

    @Parameter(name = "createdAtMin", in = ParameterIn.QUERY, description = "Minimum creation date (YYYY-MM-DD, UTC)", example = "2026-01-01")
    @Parameter(name = "createdAtMax", in = ParameterIn.QUERY, description = "Maximum creation date (YYYY-MM-DD, UTC)", example = "2026-01-31")
    @Parameter(name = "updatedAtMin", in = ParameterIn.QUERY, description = "Minimum update date (YYYY-MM-DD, UTC)", example = "2026-02-01")
    @Parameter(name = "updatedAtMax", in = ParameterIn.QUERY, description = "Maximum update date (YYYY-MM-DD, UTC)", example = "2026-02-15")
    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Page number, from 1. 1 by default", example = "1")
    @Parameter(name = "pageSize", in = ParameterIn.QUERY,
            description = "Number of results per page, 0..100. 20 by default. pageSize=0 returns all filtered results (at most 1000)",
            example = "20")
    @Parameter(name = "sortBy", in = ParameterIn.QUERY,
            description = "Field to sort by (fullName, sex, email, phone, deleted, region, role, id, createdAt, updatedAt). createdAt by default",
            example = "createdAt")
    @Parameter(name = "sortDirection", in = ParameterIn.QUERY, description = "Sort direction (ASC or DESC). DESC by default", example = "DESC")
    @GetMapping
    @PreAuthorize("@accessService.isWorker()")
    WorkerSearchResultDto search(
            @Parameter(hidden = true)
            @ModelAttribute WorkerSearchRequestDto searchRequestDto
    );

    @Operation(
            summary = "Create worker",
            description = """
                    Creates a new worker.
                    
                    Validation rules:
                    - firstName must not be blank
                    - lastName must not be blank
                    - email must be valid
                    - phone must be valid
                    - roles must not be empty
                    - regions must not be empty
                    """
    )
    @ApiResponse(responseCode = "200", description = "Worker created")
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
                                "timestamp": "2026-02-15T22:10:07.69437Z",
                                "errors": {
                                    "firstName": [
                                        "Worker's first name must not be empty"
                                    ],
                                    "lastName": [
                                        "Worker's last name must not be empty"
                                    ],
                                    "regions": [
                                        "Worker's regions must not be empty"
                                    ],
                                    "phone": [
                                        "Worker's phone must not be empty"
                                    ],
                                    "roles": [
                                        "Worker's roles must not be empty"
                                    ],
                                    "email": [
                                        "Worker's email must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Referenced entity not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-REG-001",
                                "description": "Region with id {} does not exist",
                                "developerDescription": "Region with id 2 does not exist",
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
                            """
                    )
            )
    )
    @PostMapping
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    WorkerDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Worker data",
                    required = true
            )
            @RequestBody @Valid CreateWorkerDto workerDto
    );

    @Operation(summary = "Update worker")
    @ApiResponse(
            responseCode = "200",
            description = "Worker updated",
            content = @Content(schema = @Schema(implementation = WorkerDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Validation error",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "400 BAD_REQUEST",
                                "code": "Config-VLD-001",
                                "description": "Invalid DTO",
                                "developerDescription": "Invalid DTO",
                                "timestamp": "2026-02-15T22:10:07.69437Z",
                                "errors": {
                                    "firstName": [
                                        "Worker's first name must not be empty"
                                    ],
                                    "lastName": [
                                        "Worker's last name must not be empty"
                                    ],
                                    "regions": [
                                        "Worker's regions must not be empty"
                                    ],
                                    "phone": [
                                        "Worker's phone must not be empty"
                                    ],
                                    "roles": [
                                        "Worker's roles must not be empty"
                                    ],
                                    "email": [
                                        "Worker's email must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Worker or referenced entity not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-REG-001",
                                "description": "Region with id {} does not exist",
                                "developerDescription": "Region with id 2 does not exist",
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
                            """
                    )
            )
    )
    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    WorkerDto update(
            @Parameter(description = "Worker ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated worker data",
                    required = true
            )
            @RequestBody @Valid UpdateWorkerDto workerDto
    );

    @Operation(
            summary = "Delete worker",
            description = "Marks worker as deleted: disables authentication, revokes sessions and publishes "
                    + "the user deletion event. A user cannot delete themselves."
    )
    @ApiResponse(responseCode = "200", description = "Worker marked as deleted")
    @ApiResponse(
            responseCode = "400",
            description = "User tries to delete themselves",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "400 BAD_REQUEST",
                                "code": "ROOT-USER-006",
                                "description": "User {} cannot delete themselves",
                                "timestamp": "2026-10-28T15:02:36.5220049Z",
                                "params": [
                                    {
                                        "entityClass": "WORKER",
                                        "entityType": "ENTITY",
                                        "index": 0,
                                        "id": 1
                                    }
                                ]
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Worker not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-WORK-001",
                                "description": "Worker with id {} does not exist",
                                "timestamp": "2026-10-28T15:02:36.5220049Z",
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
    @ApiResponse(
            responseCode = "409",
            description = "Worker is already deleted",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "409 CONFLICT",
                                "code": "ROOT-USER-005",
                                "description": "User {} is deleted",
                                "timestamp": "2026-10-28T15:02:36.5220049Z",
                                "params": [
                                    {
                                        "entityClass": "WORKER",
                                        "entityType": "ENTITY",
                                        "index": 0,
                                        "id": 2,
                                        "deleted": true
                                    }
                                ]
                            }
                            """)
            )
    )
    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    void delete(
            @Parameter(description = "Worker ID", required = true, example = "1")
            @PathVariable Long id
    );
}
