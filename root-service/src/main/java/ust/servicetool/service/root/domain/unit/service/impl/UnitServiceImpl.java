package ust.servicetool.service.root.domain.unit.service.impl;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.exception.code.UnitExceptionCode;
import ust.servicetool.service.root.domain.unit.repository.UnitRepository;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UnitServiceImpl implements UnitService {

    private final UnitRepository unitRepository;
    private final ErrorParamMapper errorParamMapper;

    @Override
    public Optional<Unit> findById(Long id) {
        return unitRepository.findById(id);
    }

    @Override
    public Unit getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(UnitExceptionCode.UNIT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public List<Unit> findAllByIds(Iterable<Long> ids) {
        return unitRepository.findAllById(ids);
    }

    @Override
    public List<Unit> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(UnitExceptionCode.UNIT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    public List<Unit> findAllByContractId(Long contractId) {
        return unitRepository.findAllByContractId(contractId);
    }

    @Override
    public Unit save(Unit unit) {
        return unitRepository.save(unit);
    }

    @Override
    public List<Unit> saveAll(Iterable<Unit> units) {
        return unitRepository.saveAll(units);
    }

    @Override
    public void checkSerialNumberExistence(String serialNumber) {
        if (unitRepository.existsBySerialNumber(serialNumber)) {
            throw new ValidationException(UnitExceptionCode.UNIT_SERIAL_NUMBER_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(serialNumber));
        }
    }

    @Override
    public void checkSerialNumberExistence(String serialNumber, Long excludeId) {
        if (unitRepository.existsBySerialNumberAndIdNot(serialNumber, excludeId)) {
            throw new ValidationException(UnitExceptionCode.UNIT_SERIAL_NUMBER_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(serialNumber));
        }
    }
}
