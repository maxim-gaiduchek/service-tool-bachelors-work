package ust.servicetool.service.root.domain.general.service.impl;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.exception.code.ManufacturerExceptionCode;
import ust.servicetool.service.root.domain.general.filter.ManufacturerFilter;
import ust.servicetool.service.root.domain.general.mapper.ManufacturerMapper;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.service.ManufacturerService;
import ust.servicetool.service.root.domain.unit.UnitType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ManufacturerServiceImpl implements ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;
    private final ManufacturerMapper manufacturerMapper;
    private final ErrorParamMapper errorParamMapper;

    @Override
    public Optional<Manufacturer> findById(Long id) {
        return manufacturerRepository.findById(id);
    }

    @Override
    public Manufacturer getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ManufacturerExceptionCode.MANUFACTURER_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public List<Manufacturer> findAll() {
        return manufacturerRepository.findAllByDeletedFalse();
    }

    @Override
    public List<Manufacturer> findAll(ManufacturerFilter filter) {
        if (filter == null) {
            return findAll();
        }
        var specification = filter.buildSpecificationWithSort();
        return manufacturerRepository.findAll(specification);
    }

    @Override
    public List<Manufacturer> findAllByIds(Iterable<Long> ids) {
        return manufacturerRepository.findAllById(ids);
    }

    @Override
    public List<Manufacturer> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(ManufacturerExceptionCode.MANUFACTURER_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    public Manufacturer create(ManufacturerDto manufacturerDto) {
        checkCreationPossibility(manufacturerDto.getName(), manufacturerDto.getUnitType());
        var manufacturer = manufacturerMapper.toEntity(manufacturerDto);
        manufacturer.setDeleted(false);
        return manufacturerRepository.save(manufacturer);
    }

    @Override
    public Manufacturer update(Long id, ManufacturerDto manufacturerDto) {
        checkUpdatePossibility(manufacturerDto.getName(), manufacturerDto.getUnitType(), id);
        var manufacturer = getByIdOrThrow(id);
        manufacturerMapper.update(manufacturer, manufacturerDto);
        return manufacturerRepository.save(manufacturer);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var manufacturer = getByIdOrThrow(id);
        manufacturer.setDeleted(true);
        manufacturerRepository.save(manufacturer);
    }

    private void checkCreationPossibility(String name, UnitType unitType) {
        if (manufacturerRepository.existsByNameAndUnitType(name, unitType)) {
            throw new ValidationException(ManufacturerExceptionCode.MANUFACTURER_WITH_NAME_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(name),
                    errorParamMapper.mapToParamDto(unitType));
        }
    }

    private void checkUpdatePossibility(String name, UnitType unitType, Long id) {
        if (manufacturerRepository.existsByNameAndUnitTypeAndIdNot(name, unitType, id)) {
            throw new ValidationException(ManufacturerExceptionCode.MANUFACTURER_WITH_NAME_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(name),
                    errorParamMapper.mapToParamDto(unitType));
        }
    }
}
