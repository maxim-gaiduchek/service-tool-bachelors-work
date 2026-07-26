package ust.servicetool.service.root.domain.unit.service;

import ust.servicetool.service.root.domain.unit.Unit;

import java.util.List;
import java.util.Optional;

public interface UnitService {

    Optional<Unit> findById(Long id);

    Unit getByIdOrThrow(Long id);

    List<Unit> findAllByIds(Iterable<Long> ids);

    List<Unit> getAllByIdsOrThrow(Iterable<Long> unitIds);

    List<Unit> findAllByContractId(Long contractId);

    Unit save(Unit unit);

    List<Unit> saveAll(Iterable<Unit> units);

    void checkSerialNumberExistence(String serialNumber);

    void checkSerialNumberExistence(String serialNumber, Long excludeId);
}
