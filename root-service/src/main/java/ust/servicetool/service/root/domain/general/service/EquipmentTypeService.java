package ust.servicetool.service.root.domain.general.service;

import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.filter.EquipmentTypeFilter;

import java.util.List;
import java.util.Optional;

public interface EquipmentTypeService {

    Optional<EquipmentType> findById(Long id);

    EquipmentType getByIdOrThrow(Long id);

    List<EquipmentType> findAll();

    List<EquipmentType> findAll(EquipmentTypeFilter filter);

    List<EquipmentType> findAllByIds(Iterable<Long> ids);

    List<EquipmentType> getAllByIdsOrThrow(Iterable<Long> ids);

    EquipmentType create(EquipmentTypeDto equipmentTypeDto);

    EquipmentType update(Long id, EquipmentTypeDto equipmentTypeDto);

    List<EquipmentType> saveAll(List<EquipmentType> equipmentTypes);

    void delete(Long id);
}
