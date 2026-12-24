package ust.servicetool.service.root.controller.company.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.dto.CompanySearchRequestDto;
import ust.servicetool.service.root.domain.company.dto.CompanySearchResultDto;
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

@Tag(name = "Companies", description = "Company management Config")
@RequestMapping("/companies")
public interface CompanyApi {

    @Operation(
            summary = "Get company by ID",
            description = "Returns company details by ID."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Company found",
            content = @Content(schema = @Schema(implementation = CompanyDto.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Company not found",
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
    @GetMapping("/{id}")
    @PreAuthorize("@accessService.hasAccessToCompany(#id)")
    CompanyDto get(
            @Parameter(description = "Company ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Search companies",
            description = "Returns paginated list of companies by search filters."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Search result",
            content = @Content(schema = @Schema(implementation = CompanySearchResultDto.class))
    )
    @Parameter(name = "ids", in = ParameterIn.QUERY, description = "Filter by company IDs", example = "1,2,3")
    @Parameter(name = "name", in = ParameterIn.QUERY, description = "Filter by company name like", example = "CTU Inc.")
    @Parameter(name = "address", in = ParameterIn.QUERY, description = "Filter by address like", example = "Prague")
    @Parameter(name = "registrationNumber", in = ParameterIn.QUERY, description = "Filter by registration number like", example = "12345678")
    @Parameter(name = "deleted", in = ParameterIn.QUERY, description = "Filter by deletion flag. false by default, empty for all", example = "false")

    @Parameter(name = "createdAtMin", in = ParameterIn.QUERY, description = "Minimum creation date (YYYY-MM-DD, UTC)", example = "2026-01-01")
    @Parameter(name = "createdAtMax", in = ParameterIn.QUERY, description = "Maximum creation date (YYYY-MM-DD, UTC)", example = "2026-01-31")
    @Parameter(name = "updatedAtMin", in = ParameterIn.QUERY, description = "Minimum update date (YYYY-MM-DD, UTC)", example = "2026-02-01")
    @Parameter(name = "updatedAtMax", in = ParameterIn.QUERY, description = "Maximum update date (YYYY-MM-DD, UTC)", example = "2026-02-15")
    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Page number, from 1. 1 by default", example = "1")
    @Parameter(name = "pageSize", in = ParameterIn.QUERY,
            description = "Number of results per page, 0..100. 20 by default. pageSize=0 returns all filtered results (at most 1000)",
            example = "20")
    @Parameter(name = "sortBy", in = ParameterIn.QUERY,
            description = "Field to sort by (name, address, registrationNumber, deleted, id, createdAt, updatedAt). createdAt by default",
            example = "createdAt")
    @Parameter(name = "sortDirection", in = ParameterIn.QUERY, description = "Sort direction (ASC or DESC). DESC by default", example = "DESC")
    @GetMapping
    CompanySearchResultDto search(
            @Parameter(hidden = true)
            @ModelAttribute CompanySearchRequestDto request
    );

    @Operation(
            summary = "Create company",
            description = """
                    Creates a new company.
                    
                    Validation rules (CreateGroup):
                    - name must not be blank
                    - location must not be null
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Company created",
            content = @Content(schema = @Schema(implementation = CompanyDto.class))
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
                                        "Company's name must not be empty"
                                    ],
                                    "location": [
                                        "Company's location must not be null"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Location not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-LOC-001",
                                "description": "Location with id {} does not exist",
                                "developerDescription": "Location with id 2 does not exist",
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
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    CompanyDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Company data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CompanyDto.class))
            )
            @RequestBody @Validated(CreateGroup.class) CompanyDto companyDto
    );

    @Operation(
            summary = "Update company",
            description = """
                    Updates existing company.
                    
                    Preconditions:
                    - Company must exist.
                    - name must not be blank.
                    - location must not be null.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Company updated",
            content = @Content(schema = @Schema(implementation = CompanyDto.class))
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
                                        "Company's name must not be empty"
                                    ],
                                    "location": [
                                        "Company's location must not be null"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Company or location not found",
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
    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    CompanyDto update(
            @Parameter(description = "Company ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated company data",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CompanyDto.class))
            )
            @RequestBody @Validated(UpdateGroup.class) CompanyDto companyDto
    );

    @Operation(
            summary = "Delete company",
            description = "Deletes company by ID."
    )
    @ApiResponse(responseCode = "200", description = "Company deleted")
    @ApiResponse(
            responseCode = "404",
            description = "Company not found",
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
    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    void delete(
            @Parameter(description = "Company ID", required = true, example = "1")
            @PathVariable Long id
    );
}
