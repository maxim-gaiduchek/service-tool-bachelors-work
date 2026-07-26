package ust.servicetool.service.root.controller.unit.forklift.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftSearchRequestDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftSearchResultDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Forklifts", description = "Forklift management Config")
@RequestMapping("/forklifts")
public interface ForkliftApi {

    @Operation(summary = "Get forklift by ID")
    @ApiResponse(
            responseCode = "200",
            description = "Forklift found"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Forklift not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-FKLT-001",
                                "description": "Forklift with id {} does not exist",
                                "developerDescription": "Forklift with id 2 does not exist",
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
    @GetMapping("/{id}")
    @PreAuthorize("@accessService.hasAccessToUnit(#id)")
    ForkliftDto get(
            @Parameter(description = "Forklift ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Search forklifts",
            description = "Returns paginated forklifts list."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Forklifts search result"
    )
    @Parameter(name = "ids", in = ParameterIn.QUERY, description = "Filter by forklift IDs", example = "1,2,3")
    @Parameter(name = "name", in = ParameterIn.QUERY, description = "Filter by forklift name like", example = "CTU Inc.")
    @Parameter(name = "serialNumber", in = ParameterIn.QUERY, description = "Filter by forklift serial number like", example = "123456789")
    @Parameter(name = "deleted", in = ParameterIn.QUERY, description = "Filter by deletion flag", example = "false")
    @Parameter(name = "manufacturerIds", in = ParameterIn.QUERY, description = "Filter by manufacturer IDs", example = "1,2")
    @Parameter(name = "forkliftClassIds", in = ParameterIn.QUERY, description = "Filter by forklift class IDs", example = "1,2")
    @Parameter(name = "companyIds", in = ParameterIn.QUERY, description = "Filter by company IDs", example = "1,2")
    @Parameter(name = "locationIds", in = ParameterIn.QUERY, description = "Filter by location IDs", example = "1,2")
    @Parameter(name = "createdAtMin", in = ParameterIn.QUERY, description = "Minimum creation date (YYYY-MM-DD)", example = "2026-01-01")
    @Parameter(name = "createdAtMax", in = ParameterIn.QUERY, description = "Maximum creation date (YYYY-MM-DD)", example = "2026-01-31")
    @Parameter(name = "updatedAtMin", in = ParameterIn.QUERY, description = "Minimum update date (YYYY-MM-DD)", example = "2026-02-01")
    @Parameter(name = "updatedAtMax", in = ParameterIn.QUERY, description = "Maximum update date (YYYY-MM-DD)", example = "2026-02-15")
    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Page number. 1 by default", example = "1")
    @Parameter(name = "pageSize",
            description = "Number of results per page. 20 by default. If pageSize=0, then all filtered results will be returned",
            example = "20")
    @Parameter(name = "sortBy", in = ParameterIn.QUERY,
            description = "Field to sort by (name, serialNumber, manufacturer, forkliftClass, company, location, deleted, location, id or createdAt). createdAt by default",
            example = "createdAt")
    @Parameter(name = "sortDirection", in = ParameterIn.QUERY, description = "Sort direction (ASC or DESC). DESC by default", example = "DESC")
    @GetMapping
    ForkliftSearchResultDto search(
            @Parameter(hidden = true)
            @ModelAttribute ForkliftSearchRequestDto searchRequestDto
    );

    @Operation(
            summary = "Create forklift",
            description = """
                    Creates a new forklift.
                    
                    Validation rules:
                    - serialNumber must not be blank
                    - manufacturer must not be null
                    - forkliftClass must not be null
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Forklift created"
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
                                "timestamp": "2026-02-15T21:07:08.9410478Z",
                                "errors": {
                                    "serialNumber": [
                                        "Forklift's name must not be empty"
                                    ],
                                    "forkliftClass": [
                                        "Forklift's class must not be null"
                                    ],
                                    "name": [
                                        "Forklift's name must not be empty"
                                    ],
                                    "manufacturer": [
                                        "Forklift's manufacturer must not be null"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Forklift's model not found",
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
                            """)
            )
    )
    @PostMapping
    @RolesAllowed({"ADMIN", "SERVICE_COORDINATOR"})
    ForkliftDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Forklift data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ForkliftDto.class))
            )
            @RequestBody @Validated(CreateGroup.class) ForkliftDto forkliftDto
    );

    @Operation(summary = "Update forklift")
    @ApiResponse(
            responseCode = "200",
            description = "Forklift updated",
            content = @Content(schema = @Schema(implementation = ForkliftDto.class))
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
                                "timestamp": "2026-02-15T21:07:08.9410478Z",
                                "errors": {
                                    "serialNumber": [
                                        "Forklift's serial number must not be empty"
                                    ],
                                    "forkliftClass": [
                                        "Forklift's class must not be null"
                                    ],
                                    "manufacturer": [
                                        "Forklift's manufacturer must not be null"
                                    ]
                                }
                            }
                            """)
            )
    )

    @ApiResponse(
            responseCode = "404",
            description = "Forklift or other model not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-FKLT-001",
                                "description": "Forklift with id {} does not exist",
                                "developerDescription": "Forklift with id 2 does not exist",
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
    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_COORDINATOR"})
    ForkliftDto update(
            @Parameter(description = "Forklift ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated forklift data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ForkliftDto.class))
            )
            @RequestBody @Validated(UpdateGroup.class) ForkliftDto forkliftDto
    );

    @Operation(summary = "Delete forklift")
    @ApiResponse(responseCode = "200", description = "Forklift deleted")
    @ApiResponse(
            responseCode = "404",
            description = "Forklift not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-FKLT-001",
                                "description": "Forklift with id {} does not exist",
                                "developerDescription": "Forklift with id 2 does not exist",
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
    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_COORDINATOR"})
    void delete(
            @Parameter(description = "Forklift ID", required = true, example = "1")
            @PathVariable Long id
    );
}

