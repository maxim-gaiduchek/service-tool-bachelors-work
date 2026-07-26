package ust.servicetool.service.root.controller.general.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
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

@Tag(name = "Manufacturers", description = "Manufacturer management Config")
@RequestMapping("/general/units/manufacturers")
public interface ManufacturerApi {

    @Operation(
            summary = "Get manufacturer by ID",
            description = "Returns manufacturer details by ID."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Manufacturer found",
            content = @Content(schema = @Schema(implementation = ManufacturerDto.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Manufacturer not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-MNFC-001",
                                "description": "Manufacturer with id {} does not exist",
                                "developerDescription": "Manufacturer with id 2 does not exist",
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
    @RolesAllowed({"ADMIN"})
    ManufacturerDto get(
            @Parameter(description = "Manufacturer ID", required = true, example = "1")
            @PathVariable Long id
    );

    /*@Operation(
            summary = "Get all manufacturers",
            description = "Returns list of all manufacturers."
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of manufacturers"
    )
    @GetMapping
    List<ManufacturerDto> getAll();*/

    @Operation(
            summary = "Create manufacturer",
            description = "Creates a new manufacturer. Name must not be empty."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Manufacturer created",
            content = @Content(schema = @Schema(implementation = ManufacturerDto.class))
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
                                        "Manufacturer's name must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Manufacturer already exists",
            content = @Content(schema = @Schema(implementation = ErrorDto.class))
    )
    @PostMapping
    @RolesAllowed({"ADMIN"})
    ManufacturerDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Manufacturer data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ManufacturerDto.class))
            )
            @RequestBody @Validated(CreateGroup.class) ManufacturerDto manufacturerDto
    );

    @Operation(
            summary = "Update manufacturer",
            description = "Updates an existing manufacturer. Name must not be empty."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Manufacturer updated",
            content = @Content(schema = @Schema(implementation = ManufacturerDto.class))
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
                                        "Manufacturer's name must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Manufacturer not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-MNFC-001",
                                "description": "Manufacturer with id {} does not exist",
                                "developerDescription": "Manufacturer with id 2 does not exist",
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
    ManufacturerDto update(
            @Parameter(description = "Manufacturer ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated manufacturer data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ManufacturerDto.class))
            )
            @RequestBody @Validated(UpdateGroup.class) ManufacturerDto manufacturerDto
    );

    @Operation(
            summary = "Delete manufacturer",
            description = "Deletes manufacturer by ID."
    )
    @ApiResponse(responseCode = "200", description = "Manufacturer deleted")
    @ApiResponse(
            responseCode = "404",
            description = "Manufacturer not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-MNFC-001",
                                "description": "Manufacturer with id {} does not exist",
                                "developerDescription": "Manufacturer with id 2 does not exist",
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
            @Parameter(description = "Manufacturer ID", required = true, example = "1")
            @PathVariable Long id
    );
}
