package ust.servicetool.service.root.domain.contract.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.utils.DateTimeUtils;
import ust.servicetool.service.root.domain.company.service.CompanyService;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.dto.ContractDto;
import ust.servicetool.service.root.domain.contract.dto.ContractHistoryDto;
import ust.servicetool.service.root.domain.contract.dto.ContractSearchResultDto;
import ust.servicetool.service.root.domain.contract.exception.code.ContractExceptionCode;
import ust.servicetool.service.root.domain.contract.filter.ContractFilter;
import ust.servicetool.service.root.domain.contract.mapper.ContractMapper;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.contract.service.ContractService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.component.service.ForkliftComponentService;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.forklift.service.ForkliftService;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Lazy})
public class ContractServiceImpl implements ContractService {

    private static final Set<UnitType> CONTRACTABLE_UNIT_TYPES = EnumSet.of(UnitType.FORKLIFT,
            UnitType.FORKLIFT_COMPONENT);

    private final ContractRepository contractRepository;
    private final ContractMapper contractMapper;
    private final CompanyService companyService;
    private final ErrorParamMapper errorParamMapper;
    private final HistoryService historyService;
    private final AuthorizedUserService authorizedUserService;
    private final UnitService unitService;
    private final ForkliftService forkliftService;
    private final ForkliftComponentService forkliftComponentService;

    @Override
    public Optional<Contract> findById(Long id) {
        return contractRepository.findById(id);
    }

    @Override
    public Contract getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ContractExceptionCode.CONTRACT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public ContractSearchResultDto findAll(ContractFilter filter) {
        var user = authorizedUserService.getAuthorizedUser();
        var specification = filter.buildSpecification(user.getId(), user.getCurrentRole());
        var pageable = filter.buildPageable();
        var page = contractRepository.findAll(specification, pageable);
        return contractMapper.toSearchResultDto(page, pageable.getPageNumber() + 1, page.getTotalPages(),
                page.getTotalElements());
    }

    @Override
    @Transactional
    public Contract create(ContractDto contractDto) {
        checkContractStartAndEndDates(contractDto);
        var contract = contractMapper.toEntity(contractDto);
        enrichWithModels(contract, contractDto);
        var savedContract = contractRepository.save(contract);
        var newContractHistoryDto = contractMapper.toHistoryDto(savedContract);
        historyService.createHistoryForNewEntity(newContractHistoryDto, savedContract.getId(),
                HistoryEntityType.CONTRACT, HistoryAction.CREATE_CONTRACT);
        return savedContract;
    }

    @Override
    @Transactional
    public Contract update(Long id, ContractDto contractDto) {
        checkContractStartAndEndDates(contractDto);
        var contract = getByIdOrThrow(id);
        var oldContractHistoryDto = contractMapper.toHistoryDto(contract);
        contractMapper.update(contract, contractDto);
        var savedContract = contractRepository.save(contract);
        var newContractHistoryDto = contractMapper.toHistoryDto(savedContract);
        historyService.createHistoryForUpdatedEntity(oldContractHistoryDto, newContractHistoryDto,
                savedContract.getId(), HistoryEntityType.CONTRACT, HistoryAction.UPDATE_CONTRACT);
        return savedContract;
    }

    @Override
    public Contract updateUnits(Long id, ContractDto contractDto) {
        var contract = getByIdOrThrow(id);
        checkEnded(contract);
        var oldContractHistoryDto = contractMapper.toHistoryDto(contract);
        var oldUnitsList = new ArrayList<>(contract.getUnits());
        enrichWithUnits(contract, contractDto);
        var savedContract = contractRepository.save(contract);
        var newContractHistoryDto = contractMapper.toHistoryDto(savedContract);
        historyService.createHistoryForUpdatedEntity(oldContractHistoryDto, newContractHistoryDto,
                savedContract.getId(), HistoryEntityType.CONTRACT, HistoryAction.ATTACH_UNITS_TO_CONTRACT);
        createAddUnitsToContractHistory(oldContractHistoryDto, newContractHistoryDto,
                savedContract.getId(), oldUnitsList, savedContract.getUnits());
        return savedContract;
    }

    @Override
    @Transactional
    public Contract endContract(Long id) {
        var contract = getByIdOrThrow(id);
        checkEndingPossibility(contract);
        var oldContractHistoryDto = contractMapper.toHistoryDto(contract);
        var units = unitService.findAllByContractId(contract.getId());
        contract.setContractEndDate(LocalDate.now());
        units.forEach(unit -> unit.setContract(null));
        var savedContract = contractRepository.save(contract);
        var savedUnits = unitService.saveAll(units);
        var newContractHistoryDto = contractMapper.toHistoryDto(savedContract);
        historyService.createHistoryForUpdatedEntity(oldContractHistoryDto, newContractHistoryDto,
                savedContract.getId(), HistoryEntityType.CONTRACT, HistoryAction.END_CONTRACT);
        savedUnits.forEach(unit -> createEndContractHistoryForUnit(savedContract, unit, oldContractHistoryDto,
                newContractHistoryDto));
        return savedContract;
    }

    private void checkContractStartAndEndDates(ContractDto contractDto) {
        var contractStartDate = contractDto.getContractStartDate();
        var contractEndDate = contractDto.getContractEndDate();
        if (contractEndDate != null && contractEndDate.isBefore(contractStartDate)) {
            throw new ValidationException(ContractExceptionCode.CONTRACT_HAS_BEEN_ENDED,
                    errorParamMapper.mapToParamDto(contractEndDate),
                    errorParamMapper.mapToParamDto(contractStartDate));
        }
    }

    private void checkEndingPossibility(Contract contract) {
        if (contract.getContractEndDate() != null) {
            throw new ValidationException(ContractExceptionCode.CONTRACT_HAS_BEEN_ENDED,
                    errorParamMapper.mapToParamDto(contract),
                    errorParamMapper.mapToParamDto(contract.getContractEndDate()));
        }
    }

    private void checkEnded(Contract contract) {
        var contractEndDate = contract.getContractEndDate();
        if (contractEndDate != null && DateTimeUtils.isBeforeOrEqual(contractEndDate, LocalDate.now())) {
            throw new ValidationException(ContractExceptionCode.CONTRACT_HAS_BEEN_ENDED,
                    errorParamMapper.mapToParamDto(contract),
                    errorParamMapper.mapToParamDto(contract.getContractEndDate()));
        }
    }

    private void checkUnitsAvailability(Contract contract, List<Unit> units) {
        CollectionUtils.emptyIfNull(units).stream()
                .filter(unit -> unit.getContract() != null)
                .filter(unit -> !Objects.equals(contract.getId(), unit.getContract().getId()))
                .findFirst()
                .ifPresent(unit -> {
                    throw new ValidationException(ContractExceptionCode.UNIT_IS_ALREADY_ATTACHED_TO_CONTRACT,
                            errorParamMapper.mapToParamDto(unit),
                            errorParamMapper.mapToParamDto(unit.getContract()));
                });
    }

    private void enrichWithModels(Contract contract, ContractDto contractDto) {
        var company = companyService.getByIdOrThrow(contractDto.getCompany().getId());
        contract.setCompany(company);
    }

    private void enrichWithUnits(Contract contract, ContractDto contractDto) {
        var unitIds = CollectionUtils.emptyIfNull(contractDto.getUnits()).stream()
                .map(UnitBaseInfoDto::getId)
                .collect(Collectors.toSet());
        var units = unitService.getAllByIdsOrThrow(unitIds);
        checkUnitsAvailability(contract, units);
        contract.getUnits().clear();
        contract.getUnits().addAll(units);
    }

    private void createEndContractHistoryForUnit(Contract contract, Unit unit,
                                                 ContractHistoryDto oldContractHistoryDto,
                                                 ContractHistoryDto newContractHistoryDto) {
        HistoryEntityType unitEntityType;
        HistoryAction unitAction;
        if (UnitType.FORKLIFT.equals(unit.getType())) {
            unitEntityType = HistoryEntityType.FORKLIFT;
            unitAction = HistoryAction.END_CONTRACT_FOR_FORKLIFT;
        } else if (UnitType.FORKLIFT_COMPONENT.equals(unit.getType())) {
            unitEntityType = HistoryEntityType.FORKLIFT_COMPONENT;
            unitAction = HistoryAction.END_CONTRACT_FOR_FORKLIFT_COMPONENT;
        } else {
            throw buildUnitTypeIsNotContractableException(unit.getType());
        }
        historyService.createHistoryForUpdatedLinkedEntity(oldContractHistoryDto, newContractHistoryDto, unit.getId(),
                unitEntityType, contract.getId(), HistoryEntityType.CONTRACT, unitAction);
    }

    private void createAddUnitsToContractHistory(ContractHistoryDto oldContractHistoryDto,
                                                 ContractHistoryDto newContractHistoryDto,
                                                 Long contractId,
                                                 List<Unit> oldUnitsList,
                                                 List<Unit> newUnitsList) {
        var oldUnitsMap = oldUnitsList.stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        var newUnitsMap = newUnitsList.stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        oldUnitsList.stream()
                .filter(oldUnit -> !newUnitsMap.containsKey(oldUnit.getId()))
                .forEach(unit -> {
                    HistoryEntityType entityType;
                    HistoryAction historyAction;
                    if (UnitType.FORKLIFT.equals(unit.getType())) {
                        entityType = HistoryEntityType.FORKLIFT;
                        historyAction = HistoryAction.DETACH_FORKLIFT_FROM_CONTRACT;
                    } else if (UnitType.FORKLIFT_COMPONENT.equals(unit.getType())) {
                        entityType = HistoryEntityType.FORKLIFT_COMPONENT;
                        historyAction = HistoryAction.DETACH_FORKLIFT_COMPONENT_FROM_CONTRACT;
                    } else {
                        throw buildUnitTypeIsNotContractableException(unit.getType());
                    }
                    historyService.createHistoryForUpdatedLinkedEntity(
                            oldContractHistoryDto, newContractHistoryDto,
                            unit.getId(), entityType,
                            contractId, HistoryEntityType.CONTRACT, historyAction);
                });
        newUnitsList.stream()
                .filter(newUnit -> !oldUnitsMap.containsKey(newUnit.getId()))
                .forEach(unit -> {
                    HistoryEntityType entityType;
                    HistoryAction historyAction;
                    if (UnitType.FORKLIFT.equals(unit.getType())) {
                        entityType = HistoryEntityType.FORKLIFT;
                        historyAction = HistoryAction.ATTACH_FORKLIFT_TO_CONTRACT;
                    } else if (UnitType.FORKLIFT_COMPONENT.equals(unit.getType())) {
                        entityType = HistoryEntityType.FORKLIFT_COMPONENT;
                        historyAction = HistoryAction.ATTACH_FORKLIFT_COMPONENT_TO_CONTRACT;
                    } else {
                        throw buildUnitTypeIsNotContractableException(unit.getType());
                    }
                    historyService.createHistoryForUpdatedLinkedEntity(
                            oldContractHistoryDto, newContractHistoryDto,
                            unit.getId(), entityType,
                            contractId, HistoryEntityType.CONTRACT, historyAction);
                });
    }

    private IllegalArgumentException buildUnitTypeIsNotContractableException(UnitType unitType) {
        return new IllegalArgumentException("Unit is not contractable: %s is not in %s"
                .formatted(unitType, CONTRACTABLE_UNIT_TYPES));
    }
}
