package ust.servicetool.service.root.controller.customfield;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.service.root.controller.customfield.api.CustomFieldApi;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.dto.UpdateCustomFieldsDto;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldService;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CustomFieldController implements CustomFieldApi {

    private final CustomFieldService customFieldService;

    @Override
    public List<CustomFieldDto> findAll(CustomFieldEntityType entityType, Long entityId) {
        return customFieldService.findAll(entityType, entityId);
    }

    @Override
    public List<CustomFieldDto> update(CustomFieldEntityType entityType, Long entityId,
                                       UpdateCustomFieldsDto updateDto) {
        return customFieldService.update(entityType, entityId, updateDto);
    }
}
