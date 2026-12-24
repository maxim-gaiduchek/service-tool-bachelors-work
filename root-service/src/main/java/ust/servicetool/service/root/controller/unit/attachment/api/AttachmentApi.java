package ust.servicetool.service.root.controller.unit.attachment.api;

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
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentDto;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentSearchRequestDto;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentSearchResultDto;

@Tag(name = "Truck Attachments", description = "Truck Attachment management Config")
@RequestMapping("/trucks/attachments")
public interface AttachmentApi {

    @Operation(summary = "Get truck attachment by ID")
    @ApiResponse(
            responseCode = "200",
            description = "Truck attachment found"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Truck attachment not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-TCAT-001",
                                "description": "Truck attachment with id {} does not exist",
                                "developerDescription": "Truck attachment with id 2 does not exist",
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
    AttachmentDto get(
            @Parameter(description = "Truck attachment ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Search truck attachments",
            description = "Returns paginated truck attachments list."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Truck attachments search result"
    )
    @Parameter(name = "ids", in = ParameterIn.QUERY, description = "Filter by attachment IDs", example = "1,2,3")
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
    @Parameter(name = "truckIds", in = ParameterIn.QUERY, description = "Filter by truck IDs", example = "1,2")

    @Parameter(name = "createdAtMin", in = ParameterIn.QUERY, description = "Minimum creation date (YYYY-MM-DD, UTC)", example = "2026-01-01")
    @Parameter(name = "createdAtMax", in = ParameterIn.QUERY, description = "Maximum creation date (YYYY-MM-DD, UTC)", example = "2026-01-31")
    @Parameter(name = "updatedAtMin", in = ParameterIn.QUERY, description = "Minimum update date (YYYY-MM-DD, UTC)", example = "2026-02-01")
    @Parameter(name = "updatedAtMax", in = ParameterIn.QUERY, description = "Maximum update date (YYYY-MM-DD, UTC)", example = "2026-02-15")
    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Page number, from 1. 1 by default", example = "1")
    @Parameter(name = "pageSize", in = ParameterIn.QUERY,
            description = "Number of results per page, 0..100. 20 by default. pageSize=0 returns all filtered results (at most 1000)",
            example = "20")
    @Parameter(name = "sortBy", in = ParameterIn.QUERY,
            description = "Field to sort by (serialNumber, model, yearOfProduction, deleted, manufacturer, equipmentType, contract, location, region, company, truck, id, createdAt, updatedAt). createdAt by default",
            example = "createdAt")
    @Parameter(name = "sortDirection", in = ParameterIn.QUERY, description = "Sort direction (ASC or DESC). DESC by default", example = "DESC")
    @GetMapping
    AttachmentSearchResultDto search(
            @Parameter(hidden = true)
            @ModelAttribute AttachmentSearchRequestDto searchRequestDto
    );

    @Operation(
            summary = "Create truck attachment",
            description = """
                    Creates a new truck attachment.
                    
                    Validation rules:
                    - serialNumber must not be blank
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Truck attachment created"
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
                                        "Truck attachment's serial number must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @PostMapping
    @RolesAllowed({"ADMIN", "SERVICE_COORDINATOR"})
    @PreAuthorize("@accessService.hasAccessToLocation(#attachmentDto.location.id)")
    AttachmentDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Truck Attachment data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = AttachmentDto.class))
            )
            @RequestBody @Validated(CreateGroup.class) AttachmentDto attachmentDto
    );

    @Operation(summary = "Update truck attachment")
    @ApiResponse(
            responseCode = "200",
            description = "Truck Attachment updated",
            content = @Content(schema = @Schema(implementation = AttachmentDto.class))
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
                                        "Truck Attachment's serial number must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Truck attachment not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-FKLT-001",
                                "description": "Truck attachment with id {} does not exist",
                                "developerDescription": "Truck attachment with id 2 does not exist",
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
                  + "and @accessService.hasAccessToLocation(#attachmentDto.location.id)")
    AttachmentDto update(
            @Parameter(description = "Truck Attachment ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated truck attachment data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = AttachmentDto.class))
            )
            @RequestBody @Validated(UpdateGroup.class) AttachmentDto attachmentDto
    );

    @Operation(summary = "Delete truck attachment")
    @ApiResponse(responseCode = "200", description = "Truck attachment deleted")
    @ApiResponse(
            responseCode = "404",
            description = "Truck attachment not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-FKLT-001",
                                "description": "Truck attachment with id {} does not exist",
                                "developerDescription": "Truck attachment with id 2 does not exist",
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
            @Parameter(description = "Truck attachment ID", required = true, example = "1")
            @PathVariable Long id
    );
}

