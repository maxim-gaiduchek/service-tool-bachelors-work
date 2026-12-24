package ust.servicetool.service.root.controller.general.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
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
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.dto.ModelSearchRequestDto;

import java.util.List;

@Tag(name = "Models", description = "Unit models; every model belongs to one manufacturer")
@RequestMapping("/general/units/models")
public interface ModelApi {

    @Operation(summary = "Get model by ID")
    @ApiResponse(responseCode = "200", description = "Model found",
            content = @Content(schema = @Schema(implementation = ModelDto.class)))
    @ApiResponse(responseCode = "404", description = "ROOT-MODL-001: model not found",
            content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    @GetMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    ModelDto get(
            @Parameter(description = "Model ID", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Search models",
            description = """
                    Not paged. Parameters: `name` (contains, ignoring case), `manufacturerIds`, `unitTypes` (of the
                    manufacturer), `deleted` (default `false`, empty value = all), `ids`, `createdAtMin` / `createdAtMax`,
                    `updatedAtMin` / `updatedAtMax`. `sortBy`: `name`, `manufacturer`, `unitType`, `deleted`, `id`,
                    `createdAt` (default), `updatedAt`; `sortDirection`: `ASC` / `DESC` (default).
                    """
    )
    @ApiResponse(responseCode = "200", description = "Models")
    @GetMapping
    List<ModelDto> findAll(@ModelAttribute ModelSearchRequestDto requestDto);

    @Operation(summary = "Create model", description = "Name is unique within the manufacturer, ignoring case.")
    @ApiResponse(responseCode = "200", description = "Model created",
            content = @Content(schema = @Schema(implementation = ModelDto.class)))
    @ApiResponse(responseCode = "400", description = "API-VLD-001: invalid DTO; ROOT-MODL-002: name already exists",
            content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    @ApiResponse(responseCode = "404", description = "ROOT-MNFC-001: manufacturer not found",
            content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    @PostMapping
    @RolesAllowed({"ADMIN"})
    ModelDto create(@RequestBody @Validated(CreateGroup.class) ModelDto modelDto);

    @Operation(summary = "Update model",
            description = "Changes name, description and manufacturer (only to a manufacturer of the same unit type).")
    @ApiResponse(responseCode = "200", description = "Model updated",
            content = @Content(schema = @Schema(implementation = ModelDto.class)))
    @ApiResponse(responseCode = "400",
            description = "API-VLD-001: invalid DTO; ROOT-MODL-002: name already exists; ROOT-MODL-004: other unit type",
            content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    @ApiResponse(responseCode = "404", description = "ROOT-MODL-001 / ROOT-MNFC-001: model or manufacturer not found",
            content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    ModelDto update(
            @Parameter(description = "Model ID", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody @Validated(UpdateGroup.class) ModelDto modelDto
    );

    @Operation(summary = "Delete model", description = "Soft delete: units keep the model.")
    @ApiResponse(responseCode = "200", description = "Model deleted")
    @ApiResponse(responseCode = "404", description = "ROOT-MODL-001: model not found",
            content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    void delete(
            @Parameter(description = "Model ID", required = true, example = "1")
            @PathVariable Long id
    );
}
