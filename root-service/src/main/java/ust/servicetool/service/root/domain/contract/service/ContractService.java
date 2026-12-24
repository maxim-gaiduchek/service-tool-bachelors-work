package ust.servicetool.service.root.domain.contract.service;

import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.contract.dto.ContractDto;
import ust.servicetool.service.root.domain.contract.dto.ContractSearchResultDto;
import ust.servicetool.service.root.domain.contract.filter.ContractFilter;

import java.util.Optional;

public interface ContractService {

    Optional<Contract> findById(Long id);

    Contract getByIdOrThrow(Long id);

    ContractSearchResultDto findAll(ContractFilter filter);

    Contract create(ContractDto contractDto);

    Contract update(Long id, ContractDto contractDto);

    Contract updateUnits(Long id, ContractDto contractDto);

    Contract endContract(Long id);

    void checkUnitCanBeAttached(Contract contract, Unit unit);
}
