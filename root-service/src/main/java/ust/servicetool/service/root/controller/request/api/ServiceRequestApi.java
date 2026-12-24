package ust.servicetool.service.root.controller.request.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestSearchRequestDto;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestSearchResultDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Service Requests", description = "Service request management Config")
@RequestMapping("/service-requests")
public interface ServiceRequestApi {

    @Operation(summary = "Get service request by ID")
    @ApiResponse(responseCode = "200", description = "Service request found")
    @ApiResponse(
            responseCode = "404",
            description = "Service request not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-SREQ-001",
                                "description": "Service request with id {} does not exist",
                                "developerDescription": "Service request with id 5 does not exist",
                                "timestamp": "2026-02-15T15:02:36.5220049Z",
                                "params": [
                                    {
                                        "entityClass": "LONG",
                                        "entityType": "VALUE",
                                        "index": 0,
                                        "value": "5"
                                    }
                                ]
                            }
                            """)
            )
    )
    @GetMapping("/{id}")
    @PreAuthorize("@accessService.hasAccessToServiceRequest(#id)")
    ServiceRequestDto get(
            @Parameter(description = "Service request ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Search service requests",
            description = "Returns paginated service requests list."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Service requests search result",
            content = @Content(schema = @Schema(implementation = ServiceRequestSearchResultDto.class))
    )
    @Parameter(name = "ids", in = ParameterIn.QUERY, description = "Filter by request IDs", example = "1,2,3")
    @Parameter(name = "preferredExecutionDateMin", in = ParameterIn.QUERY, description = "Minimum preferred execution date (YYYY-MM-DD)", example = "2026-01-01")
    @Parameter(name = "preferredExecutionDateMax", in = ParameterIn.QUERY, description = "Maximum preferred execution date (YYYY-MM-DD)", example = "2026-01-31")
    @Parameter(name = "preferredExecutionTimeMin", in = ParameterIn.QUERY, description = "Minimum preferred execution time (HH:mm)", example = "08:00")
    @Parameter(name = "preferredExecutionTimeMax", in = ParameterIn.QUERY, description = "Maximum preferred execution time (HH:mm)", example = "17:00")
    @Parameter(name = "requestTypeIds", in = ParameterIn.QUERY, description = "Filter by request type IDs", example = "1,2")
    @Parameter(name = "requestStatusIds", in = ParameterIn.QUERY, description = "Filter by request status IDs", example = "1,2")
    @Parameter(name = "requestStatusGroups", in = ParameterIn.QUERY, description = "Filter by request status groups", example = "PENDING,IN_PROGRESS")
    @Parameter(name = "unitIds", in = ParameterIn.QUERY, description = "Filter by unit IDs", example = "1,2")
    @Parameter(name = "locationIds", in = ParameterIn.QUERY, description = "Filter by unit location IDs", example = "1,2")
    @Parameter(name = "regionIds", in = ParameterIn.QUERY, description = "Filter by unit region IDs", example = "1,2")
    @Parameter(name = "companyIds", in = ParameterIn.QUERY, description = "Filter by unit company IDs", example = "1,2")
    @Parameter(name = "createdByContactPersonIds", in = ParameterIn.QUERY, description = "Filter by author contact person IDs", example = "1,2")

    @Parameter(name = "createdAtMin", in = ParameterIn.QUERY, description = "Minimum creation date (YYYY-MM-DD, UTC)", example = "2026-01-01")
    @Parameter(name = "createdAtMax", in = ParameterIn.QUERY, description = "Maximum creation date (YYYY-MM-DD, UTC)", example = "2026-01-31")
    @Parameter(name = "updatedAtMin", in = ParameterIn.QUERY, description = "Minimum update date (YYYY-MM-DD, UTC)", example = "2026-02-01")
    @Parameter(name = "updatedAtMax", in = ParameterIn.QUERY, description = "Maximum update date (YYYY-MM-DD, UTC)", example = "2026-02-15")
    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Page number, from 1. 1 by default", example = "1")
    @Parameter(name = "pageSize", in = ParameterIn.QUERY,
            description = "Number of results per page, 0..100. 20 by default. pageSize=0 returns all filtered results (at most 1000)",
            example = "20")
    @Parameter(name = "sortBy", in = ParameterIn.QUERY,
            description = "Field to sort by (preferredExecutionDateTime, requestType, requestStatus, requestStatusGroup, unit, createdByContactPerson, id, createdAt, updatedAt). createdAt by default",
            example = "createdAt")
    @Parameter(name = "sortDirection", in = ParameterIn.QUERY, description = "Sort direction (ASC or DESC). DESC by default", example = "DESC")
    @GetMapping
    ServiceRequestSearchResultDto search(
            @Parameter(hidden = true)
            @ModelAttribute ServiceRequestSearchRequestDto searchRequestDto
    );

    @Operation(
            summary = "Create service request",
            description = """
                    Creates a new service request.
                    
                    Validation rules:
                    - truck must not be null
                    - requestType must not be null
                    - requestStatus must not be null
                    """
    )
    @ApiResponse(responseCode = "200", description = "Service request created")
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
                                "timestamp": "2026-02-15T21:33:08.7460442Z",
                                "errors": {
                                    "requestType": [
                                        "Service request's type must not be null"
                                    ],
                                    "truck": [
                                        "Service request's truck must not be null"
                                    ],
                                    "requestStatus": [
                                        "Service request's status must not be null"
                                    ]
                                }
                            }
                            """
                    )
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
                                "code": "ROOT-COM-001",
                                "description": "Company with id {} does not exist",
                                "developerDescription": "Company with id 2 does not exist",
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
    @PreAuthorize("hasRole('COMPANY_CONTACT_PERSON') and @accessService.hasAccessToUnits(#serviceRequestDto.units.![id])")
    ServiceRequestDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Service request data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ServiceRequestDto.class))
            )
            @RequestBody @Validated(CreateGroup.class) ServiceRequestDto serviceRequestDto
    );

    @Operation(summary = "Update service request")
    @ApiResponse(
            responseCode = "200",
            description = "Service request updated"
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
                                "timestamp": "2026-02-15T21:33:08.7460442Z",
                                "errors": {
                                    "requestType": [
                                        "Service request's type must not be null"
                                    ],
                                    "truck": [
                                        "Service request's truck must not be null"
                                    ],
                                    "requestStatus": [
                                        "Service request's status must not be null"
                                    ]
                                }
                            }
                            """
                    )
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Service request or referenced entity not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-COM-001",
                                "description": "Company with id {} does not exist",
                                "developerDescription": "Company with id 2 does not exist",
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
                    ))
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE_COORDINATOR') and @accessService.hasAccessToServiceRequest(#id)")
    ServiceRequestDto update(
            @Parameter(description = "Service request ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated service request data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ServiceRequestDto.class))
            )
            @RequestBody @Validated(UpdateGroup.class) ServiceRequestDto serviceRequestDto
    );
}
