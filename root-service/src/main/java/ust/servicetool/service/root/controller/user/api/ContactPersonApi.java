package ust.servicetool.service.root.controller.user.api;

import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonSearchRequestDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonSearchResultDto;
import ust.servicetool.service.root.domain.user.dto.CreateContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.UpdateContactPersonDto;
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

@Tag(name = "Contact People", description = "Contact person management Config")
@RequestMapping("/contact-people")
public interface ContactPersonApi {

    @Operation(summary = "Get contact person by ID")
    @ApiResponse(responseCode = "200", description = "Contact person found")
    @ApiResponse(
            responseCode = "404",
            description = "Contact person not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-CTPS-001",
                                "description": "Contact person with id {} does not exist",
                                "developerDescription": "Contact person with id 2 does not exist",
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
    ContactPersonDto get(
            @Parameter(description = "Contact person ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Search contact people",
            description = "Returns paginated contact people list."
    )
    @ApiResponse(responseCode = "200", description = "Contact people search result")

    @Parameter(name = "ids", in = ParameterIn.QUERY, description = "Filter by contact person IDs", example = "1,2")
    @Parameter(name = "sexes", in = ParameterIn.QUERY, description = "Filter by sexes", example = "MALE,FEMALE")
    @Parameter(name = "email", in = ParameterIn.QUERY, description = "Filter by email like", example = "john@")
    @Parameter(name = "phone", in = ParameterIn.QUERY, description = "Filter by phone like", example = "+420")
    @Parameter(name = "deleted", in = ParameterIn.QUERY, description = "Filter by deletion flag. false by default, empty for all", example = "false")
    @Parameter(name = "companyIds", in = ParameterIn.QUERY, description = "Filter by company IDs", example = "1,2")
    @Parameter(name = "locationIds", in = ParameterIn.QUERY, description = "Filter by location IDs", example = "1,2")

    @Parameter(name = "createdAtMin", in = ParameterIn.QUERY, description = "Minimum creation date (YYYY-MM-DD, UTC)", example = "2026-01-01")
    @Parameter(name = "createdAtMax", in = ParameterIn.QUERY, description = "Maximum creation date (YYYY-MM-DD, UTC)", example = "2026-01-31")
    @Parameter(name = "updatedAtMin", in = ParameterIn.QUERY, description = "Minimum update date (YYYY-MM-DD, UTC)", example = "2026-02-01")
    @Parameter(name = "updatedAtMax", in = ParameterIn.QUERY, description = "Maximum update date (YYYY-MM-DD, UTC)", example = "2026-02-15")
    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Page number, from 1. 1 by default", example = "1")
    @Parameter(name = "pageSize", in = ParameterIn.QUERY,
            description = "Number of results per page, 0..100. 20 by default. pageSize=0 returns all filtered results (at most 1000)",
            example = "20")
    @Parameter(name = "sortBy", in = ParameterIn.QUERY,
            description = "Field to sort by (fullName, sex, email, phone, deleted, company, location, id, createdAt, updatedAt). createdAt by default",
            example = "createdAt")
    @Parameter(name = "sortDirection", in = ParameterIn.QUERY, description = "Sort direction (ASC or DESC). DESC by default", example = "DESC")
    @GetMapping
    @PreAuthorize("@accessService.isWorker()")
    ContactPersonSearchResultDto search(
            @Parameter(hidden = true)
            @ModelAttribute ContactPersonSearchRequestDto searchRequestDto
    );

    @Operation(
            summary = "Create contact person",
            description = """
                    Creates a new contact person.
                    
                    Validation rules:
                    - firstName must not be blank
                    - lastName must not be blank
                    - email must be valid
                    - phone must be valid
                    - companyIds must not be empty
                    """
    )
    @ApiResponse(responseCode = "200", description = "Contact person created")
    @ApiResponse(
            responseCode = "400",
            description = "Validation error",
            content = @Content(schema = @Schema(implementation = ErrorDto.class))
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
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    ContactPersonDto create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Contact person data",
                    required = true
            )
            @RequestBody @Valid CreateContactPersonDto contactPersonDto
    );

    @Operation(summary = "Update contact person")
    @ApiResponse(responseCode = "200", description = "Contact person updated")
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
                                "timestamp": "2026-02-15T22:31:50.8489744Z",
                                "errors": {
                                    "lastName": [
                                        "Contact person's last name must not be empty"
                                    ],
                                    "firstName": [
                                        "Contact person's first name must not be empty"
                                    ],
                                    "phone": [
                                        "Contact person's phone must not be empty"
                                    ],
                                    "company": [
                                        "Contact person's company must not be null"
                                    ],
                                    "email": [
                                        "Contact person's email must not be empty"
                                    ]
                                }
                            }
                            """)
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Contact person or referenced entity not found",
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
    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_MANAGER"})
    ContactPersonDto update(
            @Parameter(description = "Contact person ID", required = true, example = "1")
            @PathVariable Long id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated contact person data",
                    required = true
            )
            @RequestBody @Valid UpdateContactPersonDto contactPersonDto
    );

    @Operation(
            summary = "Delete contact person",
            description = "Marks contact person as deleted: disables authentication, revokes sessions and publishes "
                    + "the user deletion event. A user cannot delete themselves."
    )
    @ApiResponse(responseCode = "200", description = "Contact person marked as deleted")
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
                                        "entityClass": "CONTACT_PERSON",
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
            description = "Contact person not found",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorDto.class),
                    examples = @ExampleObject(value = """
                            {
                                "statusCode": "404 NOT_FOUND",
                                "code": "ROOT-CTPS-001",
                                "description": "Contact person with id {} does not exist",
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
            description = "Contact person is already deleted",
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
                                        "entityClass": "CONTACT_PERSON",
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
            @Parameter(description = "Contact person ID", required = true, example = "1")
            @PathVariable Long id
    );
}
