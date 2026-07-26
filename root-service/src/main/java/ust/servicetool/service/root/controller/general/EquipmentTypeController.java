package ust.servicetool.service.root.controller.general;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeSearchRequestDto;
import ust.servicetool.service.root.domain.general.mapper.EquipmentTypeMapper;
import ust.servicetool.service.root.domain.general.service.EquipmentTypeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Equipment Types", description = "Equipment Type management API")
@RestController
@RequestMapping("/general/units/equipment-types")
@RequiredArgsConstructor
public class EquipmentTypeController {

    private final EquipmentTypeService equipmentTypeService;
    private final EquipmentTypeMapper equipmentTypeMapper;

    @GetMapping("/{id}")
    public EquipmentTypeDto get(@PathVariable Long id) {
        var equipmentType = equipmentTypeService.getByIdOrThrow(id);
        return equipmentTypeMapper.toDto(equipmentType);
    }

    @GetMapping
    public List<EquipmentTypeDto> findAll(@ModelAttribute EquipmentTypeSearchRequestDto requestDto) {
        var filter = equipmentTypeMapper.requestToFilter(requestDto);
        var equipmentTypes = equipmentTypeService.findAll(filter);
        return equipmentTypeMapper.toDtos(equipmentTypes);
    }

    @PostMapping
    @RolesAllowed({"ADMIN"})
    public EquipmentTypeDto create(@RequestBody @Validated(CreateGroup.class) EquipmentTypeDto equipmentTypeDto) {
        var equipmentType = equipmentTypeService.create(equipmentTypeDto);
        return equipmentTypeMapper.toDto(equipmentType);
    }

    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    public EquipmentTypeDto update(@PathVariable Long id,
                                   @RequestBody @Validated(UpdateGroup.class) EquipmentTypeDto equipmentTypeDto) {
        var equipmentType = equipmentTypeService.update(id, equipmentTypeDto);
        return equipmentTypeMapper.toDto(equipmentType);
    }

    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    public void delete(@PathVariable Long id) {
        equipmentTypeService.delete(id);
    }
}
