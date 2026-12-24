package ust.servicetool.service.root.domain.contract.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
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
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldUpdateService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Lazy})
public class ContractServiceImpl implements ContractService {

    private final ContractRepository contractRepository;
    private final ContractMapper contractMapper;
    private final CompanyService companyService;
    private final ErrorParamMapper errorParamMapper;
    private final HistoryService historyService;
    private final AuthorizedUserService authorizedUserService;
    private final UnitService unitService;
    private final CustomFieldUpdateService customFieldUpdateService;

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
        var specification = filter.buildSpecificationWithSort(user.getId(), user.getCurrentRole());
        var pageable = filter.buildPageable();
        var page = contractRepository.findAll(specification, pageable);
        return contractMapper.toSearchResultDto(page, pageable.getPageNumber() + 1, page.getTotalPages(),
                page.getTotalElements());
    }

    @Override
    @Transactional
    public Contract create(ContractDto contractDto) {
        checkContractStartAndEndDates(contractDto);
        var contractNumber = StringUtils.trim(contractDto.getContractNumber());
        checkContractNumberExistence(contractNumber);
        var contract = contractMapper.toEntity(contractDto);
        contract.setContractNumber(contractNumber);
        enrichWithModels(contract, contractDto);
        var savedContract = contractRepository.save(contract);
        var newContractHistoryDto = contractMapper.toHistoryDto(savedContract);
        historyService.createHistoryForNewEntity(newContractHistoryDto, savedContract.getId(),
                HistoryEntityType.CONTRACT, HistoryAction.CREATE_CONTRACT);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.CONTRACT, savedContract,
                contractDto.getCustomFields());
        return savedContract;
    }

    @Override
    @Transactional
    public Contract update(Long id, ContractDto contractDto) {
        checkContractStartAndEndDates(contractDto);
        var contract = getByIdOrThrow(id);
        var contractNumber = StringUtils.trim(contractDto.getContractNumber());
        checkContractNumberExistence(contractNumber, contract.getId());
        var oldContractHistoryDto = contractMapper.toHistoryDto(contract);
        contractMapper.update(contract, contractDto);
        contract.setContractNumber(contractNumber);
        var savedContract = contractRepository.save(contract);
        var newContractHistoryDto = contractMapper.toHistoryDto(savedContract);
        historyService.createHistoryForUpdatedEntity(oldContractHistoryDto, newContractHistoryDto,
                savedContract.getId(), HistoryEntityType.CONTRACT, HistoryAction.UPDATE_CONTRACT);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.CONTRACT, savedContract,
                contractDto.getCustomFields());
        return savedContract;
    }

    @Override
    @Transactional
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

    @Override
    public void checkUnitCanBeAttached(Contract contract, Unit unit) {
        checkEnded(contract);
        checkUnitCompany(contract, unit);
    }

    private void checkUnitCompany(Contract contract, Unit unit) {
        var unitCompanyId = unit.getLocation().getCompany().getId();
        if (!Objects.equals(unitCompanyId, contract.getCompany().getId())) {
            throw new ValidationException(ContractExceptionCode.UNIT_LOCATION_COMPANY_DIFFERS_FROM_CONTRACT,
                    errorParamMapper.mapToParamDto(unit),
                    errorParamMapper.mapToParamDto(contract));
        }
    }

    private void checkContractStartAndEndDates(ContractDto contractDto) {
        var contractStartDate = contractDto.getContractStartDate();
        var contractEndDate = contractDto.getContractEndDate();
        if (contractEndDate != null && contractEndDate.isBefore(contractStartDate)) {
            throw new ValidationException(ContractExceptionCode.CONTRACT_END_CANNOT_BE_BEFORE_START,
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

    private void checkContractNumberExistence(String contractNumber) {
        if (contractRepository.existsByContractNumber(contractNumber)) {
            throw new ValidationException(ContractExceptionCode.CONTRACT_WITH_NUMBER_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(contractNumber));
        }
    }

    private void checkContractNumberExistence(String contractNumber, Long id) {
        if (contractRepository.existsByContractNumberAndIdNot(contractNumber, id)) {
            throw new ValidationException(ContractExceptionCode.CONTRACT_WITH_NUMBER_ALREADY_EXISTS,
                    errorParamMapper.mapToParamDto(contractNumber));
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
        units.stream()
                .filter(unit -> unit.getContract() == null)
                .forEach(unit -> checkUnitCompany(contract, unit));
        contract.getUnits().stream()
                .filter(unit -> !unitIds.contains(unit.getId()))
                .forEach(unit -> unit.setContract(null));
        units.forEach(unit -> unit.setContract(contract));
        contract.getUnits().clear();
        contract.getUnits().addAll(units);
    }

    private void createEndContractHistoryForUnit(Contract contract, Unit unit,
                                                 ContractHistoryDto oldContractHistoryDto,
                                                 ContractHistoryDto newContractHistoryDto) {
        HistoryEntityType unitEntityType;
        HistoryAction unitAction;
        if (UnitType.TRUCK.equals(unit.getType())) {
            unitEntityType = HistoryEntityType.TRUCK;
            unitAction = HistoryAction.END_CONTRACT_FOR_TRUCK;
        } else if (UnitType.ATTACHMENT.equals(unit.getType())) {
            unitEntityType = HistoryEntityType.ATTACHMENT;
            unitAction = HistoryAction.END_CONTRACT_FOR_ATTACHMENT;
        } else {
            throw buildUnitTypeIsNotContractableException(unit);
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
                    if (UnitType.TRUCK.equals(unit.getType())) {
                        entityType = HistoryEntityType.TRUCK;
                        historyAction = HistoryAction.DETACH_TRUCK_FROM_CONTRACT;
                    } else if (UnitType.ATTACHMENT.equals(unit.getType())) {
                        entityType = HistoryEntityType.ATTACHMENT;
                        historyAction = HistoryAction.DETACH_ATTACHMENT_FROM_CONTRACT;
                    } else {
                        throw buildUnitTypeIsNotContractableException(unit);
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
                    if (UnitType.TRUCK.equals(unit.getType())) {
                        entityType = HistoryEntityType.TRUCK;
                        historyAction = HistoryAction.ATTACH_TRUCK_TO_CONTRACT;
                    } else if (UnitType.ATTACHMENT.equals(unit.getType())) {
                        entityType = HistoryEntityType.ATTACHMENT;
                        historyAction = HistoryAction.ATTACH_ATTACHMENT_TO_CONTRACT;
                    } else {
                        throw buildUnitTypeIsNotContractableException(unit);
                    }
                    historyService.createHistoryForUpdatedLinkedEntity(
                            oldContractHistoryDto, newContractHistoryDto,
                            unit.getId(), entityType,
                            contractId, HistoryEntityType.CONTRACT, historyAction);
                });
    }

    private ValidationException buildUnitTypeIsNotContractableException(Unit unit) {
        return new ValidationException(ContractExceptionCode.UNIT_TYPE_IS_NOT_CONTRACTABLE,
                errorParamMapper.mapToParamDto(unit));
    }
}
