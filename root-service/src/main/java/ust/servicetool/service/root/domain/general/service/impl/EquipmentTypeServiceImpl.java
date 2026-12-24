package ust.servicetool.service.root.domain.general.service.impl;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.exception.code.EquipmentTypeExceptionCode;
import ust.servicetool.service.root.domain.general.filter.EquipmentTypeFilter;
import ust.servicetool.service.root.domain.general.mapper.EquipmentTypeMapper;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.service.EquipmentTypeService;
import ust.servicetool.service.root.domain.unit.UnitType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Lazy})
public class EquipmentTypeServiceImpl implements EquipmentTypeService {

    private final EquipmentTypeRepository equipmentTypeRepository;
    private final EquipmentTypeMapper equipmentTypeMapper;
    private final ErrorParamMapper errorParamMapper;

    @Override
    public Optional<EquipmentType> findById(Long id) {
        return equipmentTypeRepository.findById(id);
    }

    @Override
    public EquipmentType getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(EquipmentTypeExceptionCode.EQUIPMENT_TYPE_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public List<EquipmentType> findAll() {
        return equipmentTypeRepository.findAllByDeletedFalse();
    }

    @Override
    public List<EquipmentType> findAll(EquipmentTypeFilter filter) {
        if (filter == null) {
            return findAll();
        }
        var specification = filter.buildSpecificationWithSort();
        return equipmentTypeRepository.findAll(specification);
    }

    @Override
    public List<EquipmentType> findAllByIds(Iterable<Long> ids) {
        return equipmentTypeRepository.findAllById(ids);
    }

    @Override
    public List<EquipmentType> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(EquipmentTypeExceptionCode.EQUIPMENT_TYPE_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    public EquipmentType create(EquipmentTypeDto equipmentTypeDto) {
        checkCreationPossibility(equipmentTypeDto.getNames(), equipmentTypeDto.getUnitType());
        var equipmentType = equipmentTypeMapper.toEntity(equipmentTypeDto);
        equipmentType.setDeleted(false);
        return equipmentTypeRepository.save(equipmentType);
    }

    @Override
    public EquipmentType update(Long id, EquipmentTypeDto equipmentTypeDto) {
        checkUpdatePossibility(equipmentTypeDto.getNames(), equipmentTypeDto.getUnitType(), id);
        var equipmentType = getByIdOrThrow(id);
        equipmentTypeMapper.update(equipmentType, equipmentTypeDto);
        return equipmentTypeRepository.save(equipmentType);
    }

    @Override
    public List<EquipmentType> saveAll(List<EquipmentType> equipmentTypes) {
        return equipmentTypeRepository.saveAll(equipmentTypes);
    }

    @Override
    public void delete(Long id) {
        var equipmentType = getByIdOrThrow(id);
        equipmentType.setDeleted(true);
        equipmentTypeRepository.save(equipmentType);
    }

    private void checkCreationPossibility(Map<LanguageCode, String> names, UnitType unitType) {
        MapUtils.emptyIfNull(names).entrySet().stream()
                .filter(entry -> equipmentTypeRepository.existsByNameAndUnitType(
                        entry.getValue(), entry.getKey().name(), unitType.name()))
                .findFirst()
                .ifPresent(entry -> {
                    throw new ValidationException(EquipmentTypeExceptionCode.EQUIPMENT_TYPE_WITH_NAME_ALREADY_EXISTS,
                            errorParamMapper.mapToParamDto(entry.getValue()),
                            errorParamMapper.mapToParamDto(entry.getKey()));
                });
    }

    private void checkUpdatePossibility(Map<LanguageCode, String> names, UnitType unitType, Long id) {
        MapUtils.emptyIfNull(names).entrySet().stream()
                .filter(entry -> equipmentTypeRepository.existsByNameAndUnitTypeAndIdNot(
                        entry.getValue(), entry.getKey().name(), unitType.name(), id))
                .findFirst()
                .ifPresent(entry -> {
                    throw new ValidationException(EquipmentTypeExceptionCode.EQUIPMENT_TYPE_WITH_NAME_ALREADY_EXISTS,
                            errorParamMapper.mapToParamDto(entry.getValue()),
                            errorParamMapper.mapToParamDto(entry.getKey()));
                });
    }
}
