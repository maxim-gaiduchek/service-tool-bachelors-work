package ust.servicetool.service.root.controller.location.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Tag(name = "Regions", description = "Region management Config")
@RequestMapping("/regions")
public interface RegionApi {

    @Operation(
            summary = "Get region by ID",
            description = "Returns region details by ID."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Region found",
            content = @Content(schema = @Schema(implementation = RegionDto.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Region not found",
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
                            """)
            )
    )
    @GetMapping("/{id}")
    @PreAuthorize("@accessService.hasAccessToRegion(#id)")
    RegionDto get(
            @Parameter(description = "Region ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Get all regions",
            description = """
                    Updates an existing region.
                    
                    Validation rules (CreateGroup):
                    - name must not be blank
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of regions"
    )
    @GetMapping
    List<RegionDto> getAll();

    @Operation(
            summary = "Create region",
            description = "Creates a new region. Name must not be empty."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Region created",
            content = @Content(schema = @Schema(implementation = RegionDto.class))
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
                                "timestamp": "2026-02-15T15:03:59.8941187Z",
                                "errors": {
                                    "name": [
                                        "Region's name must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Region already exists",
            content = @Content(schema = @Schema(implementation = ErrorDto.class))
    )
    @PostMapping
    @RolesAllowed({"ADMIN"})
    RegionDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Region data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = RegionDto.class))
            )
            @RequestBody @Validated(CreateGroup.class) RegionDto regionDto
    );

    @Operation(
            summary = "Update region",
            description = """
                    Updates an existing region.
                    
                    Validation rules (UpdateGroup):
                    - name must not be blank
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Region updated",
            content = @Content(schema = @Schema(implementation = RegionDto.class))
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
                                "timestamp": "2026-02-15T15:03:59.8941187Z",
                                "errors": {
                                    "name": [
                                        "Region's name must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Region not found",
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
                            """)
            )
    )
    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    RegionDto update(
            @Parameter(description = "Region ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated region data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = RegionDto.class))
            )
            @RequestBody @Validated(UpdateGroup.class) RegionDto regionDto
    );

    @Operation(
            summary = "Delete region",
            description = "Deletes region by ID."
    )
    @ApiResponse(responseCode = "200", description = "Region deleted")
    @ApiResponse(
            responseCode = "404",
            description = "Region not found",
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
                            """)
            )
    )
    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    void delete(
            @Parameter(description = "Region ID", required = true, example = "1")
            @PathVariable Long id
    );
}

