package ust.servicetool.service.root.controller.unit.component.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentSearchRequestDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentSearchResultDto;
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

@Tag(name = "Forklift Components", description = "Forklift Component management Config")
@RequestMapping("/forklifts/components")
public interface ForkliftComponentApi {

    @Operation(summary = "Get forklift component by ID")
    @ApiResponse(
            responseCode = "200",
            description = "Forklift component found"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Forklift component not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-FKCM-001",
                                "description": "Forklift component with id {} does not exist",
                                "developerDescription": "Forklift component with id 2 does not exist",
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
    ForkliftComponentDto get(
            @Parameter(description = "Forklift component ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Search forklift components",
            description = "Returns paginated forklift components list."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Forklift components search result"
    )
    @Parameter(name = "ids", in = ParameterIn.QUERY, description = "Filter by forklift component IDs", example = "1,2,3")
    @Parameter(name = "name", in = ParameterIn.QUERY, description = "Filter by forklift component name like", example = "CTU Inc.")
    @Parameter(name = "serialNumber", in = ParameterIn.QUERY, description = "Filter by forklift component serial number like", example = "123456789")
    @Parameter(name = "deleted", in = ParameterIn.QUERY, description = "Filter by deletion flag", example = "false")
    @Parameter(name = "createdAtMin", in = ParameterIn.QUERY, description = "Minimum creation date (YYYY-MM-DD)", example = "2026-01-01")
    @Parameter(name = "createdAtMax", in = ParameterIn.QUERY, description = "Maximum creation date (YYYY-MM-DD)", example = "2026-01-31")
    @Parameter(name = "updatedAtMin", in = ParameterIn.QUERY, description = "Minimum update date (YYYY-MM-DD)", example = "2026-02-01")
    @Parameter(name = "updatedAtMax", in = ParameterIn.QUERY, description = "Maximum update date (YYYY-MM-DD)", example = "2026-02-15")
    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Page number. 1 by default", example = "1")
    @Parameter(name = "pageSize",
            description = "Number of results per page. 20 by default. If pageSize=0, then all filtered results will be returned",
            example = "20")
    @Parameter(name = "sortBy", in = ParameterIn.QUERY,
            description = "Field to sort by (name, serialNumber, deleted, location, id or createdAt). createdAt by default",
            example = "createdAt")
    @Parameter(name = "sortDirection", in = ParameterIn.QUERY, description = "Sort direction (ASC or DESC). DESC by default", example = "DESC")
    @GetMapping
    ForkliftComponentSearchResultDto search(
            @Parameter(hidden = true)
            @ModelAttribute ForkliftComponentSearchRequestDto searchRequestDto
    );

    @Operation(
            summary = "Create forklift component",
            description = """
                    Creates a new forklift component.
                    
                    Validation rules:
                    - serialNumber must not be blank
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Forklift component created"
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
                                        "Forklift component's serial number must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @PostMapping
    @RolesAllowed({"ADMIN", "SERVICE_COORDINATOR"})
    ForkliftComponentDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "ForkliftComponent data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ForkliftComponentDto.class))
            )
            @RequestBody @Validated(CreateGroup.class) ForkliftComponentDto forkliftComponentDto
    );

    @Operation(summary = "Update forklift component")
    @ApiResponse(
            responseCode = "200",
            description = "ForkliftComponent updated",
            content = @Content(schema = @Schema(implementation = ForkliftComponentDto.class))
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
                                        "ForkliftComponent's serial number must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Forklift component not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-FKLT-001",
                                "description": "Forklift component with id {} does not exist",
                                "developerDescription": "Forklift component with id 2 does not exist",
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
    ForkliftComponentDto update(
            @Parameter(description = "ForkliftComponent ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated forklift component data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ForkliftComponentDto.class))
            )
            @RequestBody @Validated(UpdateGroup.class) ForkliftComponentDto forkliftComponentDto
    );

    @Operation(summary = "Delete forklift component")
    @ApiResponse(responseCode = "200", description = "Forklift component deleted")
    @ApiResponse(
            responseCode = "404",
            description = "Forklift component not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-FKLT-001",
                                "description": "Forklift component with id {} does not exist",
                                "developerDescription": "Forklift component with id 2 does not exist",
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
            @Parameter(description = "Forklift component ID", required = true, example = "1")
            @PathVariable Long id
    );
}

