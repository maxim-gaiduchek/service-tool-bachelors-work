package ust.servicetool.service.root.controller.customfield.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.dto.UpdateCustomFieldsDto;

import java.util.List;

@Tag(name = "Custom fields", description = "Custom fields of entities")
@RequestMapping("/custom-fields")
public interface CustomFieldApi {

    @Operation(summary = "Get custom fields of an entity visible to the current role")
    @GetMapping("/{entityType}/{entityId}")
    @PreAuthorize("@customFieldEntityService.canRead(#entityType, #entityId)")
    List<CustomFieldDto> findAll(@PathVariable CustomFieldEntityType entityType, @PathVariable Long entityId);

    @Operation(
            summary = "Create, update, reorder and delete custom fields of an entity visible to the current role",
            description = "Custom fields without id are created, with id are updated, visible ones missing in the list "
                    + "are deleted. Custom fields hidden from the current role are not changed."
    )
    @PutMapping("/{entityType}/{entityId}")
    @PreAuthorize("@customFieldEntityService.canUpdate(#entityType, #entityId)")
    List<CustomFieldDto> update(@PathVariable CustomFieldEntityType entityType, @PathVariable Long entityId,
                                @RequestBody @Valid UpdateCustomFieldsDto updateDto);
}
