package ust.servicetool.service.root.controller.unit.truck.api;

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
import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckSearchRequestDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckSearchResultDto;

@Tag(name = "Trucks", description = "Truck management Config")
@RequestMapping("/trucks")
public interface TruckApi {

    @Operation(summary = "Get truck by ID")
    @ApiResponse(
            responseCode = "200",
            description = "Truck found"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Truck not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-TRCK-001",
                                "description": "Truck with id {} does not exist",
                                "developerDescription": "Truck with id 2 does not exist",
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
    TruckDto get(
            @Parameter(description = "Truck ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Search trucks",
            description = "Returns paginated trucks list."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Trucks search result"
    )
    @Parameter(name = "ids", in = ParameterIn.QUERY, description = "Filter by truck IDs", example = "1,2,3")
    @Parameter(name = "serialNumber", in = ParameterIn.QUERY, description = "Filter by serial number like", example = "123456789")
    @Parameter(name = "model", in = ParameterIn.QUERY, description = "Filter by model name (contains, ignoring case)", example = "RX20")
    @Parameter(name = "modelIds", in = ParameterIn.QUERY, description = "Filter by model IDs", example = "1,2")
    @Parameter(name = "yearOfProductionMin", in = ParameterIn.QUERY, description = "Minimum year of production", example = "2015")
    @Parameter(name = "yearOfProductionMax", in = ParameterIn.QUERY, description = "Maximum year of production", example = "2024")
    @Parameter(name = "deleted", in = ParameterIn.QUERY, description = "Filter by deletion flag. false by default, empty for all", example = "false")
    @Parameter(name = "manufacturerIds", in = ParameterIn.QUERY, description = "Filter by manufacturer IDs (the manufacturer of the unit's model)", example = "1,2")
    @Parameter(name = "equipmentTypeIds", in = ParameterIn.QUERY, description = "Filter by equipment type IDs", example = "1,2")
    @Parameter(name = "contractIds", in = ParameterIn.QUERY, description = "Filter by contract IDs", example = "1,2")
    @Parameter(name = "companyIds", in = ParameterIn.QUERY, description = "Filter by company IDs", example = "1,2")
    @Parameter(name = "locationIds", in = ParameterIn.QUERY, description = "Filter by location IDs", example = "1,2")
    @Parameter(name = "regionIds", in = ParameterIn.QUERY, description = "Filter by region IDs", example = "1,2")
    @Parameter(name = "operatingHoursMin", in = ParameterIn.QUERY, description = "Minimum operating hours", example = "100")
    @Parameter(name = "operatingHoursMax", in = ParameterIn.QUERY, description = "Maximum operating hours", example = "5000")

    @Parameter(name = "createdAtMin", in = ParameterIn.QUERY, description = "Minimum creation date (YYYY-MM-DD, UTC)", example = "2026-01-01")
    @Parameter(name = "createdAtMax", in = ParameterIn.QUERY, description = "Maximum creation date (YYYY-MM-DD, UTC)", example = "2026-01-31")
    @Parameter(name = "updatedAtMin", in = ParameterIn.QUERY, description = "Minimum update date (YYYY-MM-DD, UTC)", example = "2026-02-01")
    @Parameter(name = "updatedAtMax", in = ParameterIn.QUERY, description = "Maximum update date (YYYY-MM-DD, UTC)", example = "2026-02-15")
    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Page number, from 1. 1 by default", example = "1")
    @Parameter(name = "pageSize", in = ParameterIn.QUERY,
            description = "Number of results per page, 0..100. 20 by default. pageSize=0 returns all filtered results (at most 1000)",
            example = "20")
    @Parameter(name = "sortBy", in = ParameterIn.QUERY,
            description = "Field to sort by (serialNumber, model, yearOfProduction, deleted, manufacturer, equipmentType, contract, location, region, company, operatingHours, id, createdAt, updatedAt). createdAt by default",
            example = "createdAt")
    @Parameter(name = "sortDirection", in = ParameterIn.QUERY, description = "Sort direction (ASC or DESC). DESC by default", example = "DESC")
    @GetMapping
    TruckSearchResultDto search(
            @Parameter(hidden = true)
            @ModelAttribute TruckSearchRequestDto searchRequestDto
    );

    @Operation(
            summary = "Create truck",
            description = """
                    Creates a new truck.
                    
                    Validation rules:
                    - serialNumber must not be blank
                    - manufacturer must not be null
                    - truckClass must not be null
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Truck created"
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
                                        "Truck's name must not be empty"
                                    ],
                                    "truckClass": [
                                        "Truck's class must not be null"
                                    ],
                                    "name": [
                                        "Truck's name must not be empty"
                                    ],
                                    "model": [
                                        "Unit's model must not be null"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Truck's model not found",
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
    @PreAuthorize("@accessService.hasAccessToLocation(#truckDto.location.id)")
    TruckDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Truck data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = TruckDto.class))
            )
            @RequestBody @Validated(CreateGroup.class) TruckDto truckDto
    );

    @Operation(summary = "Update truck")
    @ApiResponse(
            responseCode = "200",
            description = "Truck updated",
            content = @Content(schema = @Schema(implementation = TruckDto.class))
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
                                        "Truck's serial number must not be empty"
                                    ],
                                    "truckClass": [
                                        "Truck's class must not be null"
                                    ],
                                    "model": [
                                        "Unit's model must not be null"
                                    ]
                                }
                            }
                            """)
            )
    )

    @ApiResponse(
            responseCode = "404",
            description = "Truck or other model not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-TRCK-001",
                                "description": "Truck with id {} does not exist",
                                "developerDescription": "Truck with id 2 does not exist",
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
    @PreAuthorize("@accessService.hasAccessToUnit(#id) "
                  + "and @accessService.hasAccessToLocation(#truckDto.location.id)")
    TruckDto update(
            @Parameter(description = "Truck ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated truck data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = TruckDto.class))
            )
            @RequestBody @Validated(UpdateGroup.class) TruckDto truckDto
    );

    @Operation(summary = "Delete truck")
    @ApiResponse(responseCode = "200", description = "Truck deleted")
    @ApiResponse(
            responseCode = "404",
            description = "Truck not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-TRCK-001",
                                "description": "Truck with id {} does not exist",
                                "developerDescription": "Truck with id 2 does not exist",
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
    @PreAuthorize("@accessService.hasAccessToUnit(#id)")
    void delete(
            @Parameter(description = "Truck ID", required = true, example = "1")
            @PathVariable Long id
    );
}

