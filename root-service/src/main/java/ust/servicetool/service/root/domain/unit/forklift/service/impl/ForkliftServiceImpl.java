package ust.servicetool.service.root.domain.unit.forklift.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.dto.ContractBaseInfoDto;
import ust.servicetool.service.root.domain.contract.service.ContractService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.general.service.EquipmentTypeService;
import ust.servicetool.service.root.domain.general.service.ManufacturerService;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.service.LocationService;
import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentDto;
import ust.servicetool.service.root.domain.unit.component.service.ForkliftComponentService;
import ust.servicetool.service.root.domain.unit.dto.UnitDto;
import ust.servicetool.service.root.domain.unit.forklift.Forklift;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftFullInfoDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftHistoryDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftSearchResultDto;
import ust.servicetool.service.root.domain.unit.forklift.exception.code.ForkliftExceptionCode;
import ust.servicetool.service.root.domain.unit.forklift.filter.ForkliftFilter;
import ust.servicetool.service.root.domain.unit.forklift.mapper.ForkliftMapper;
import ust.servicetool.service.root.domain.unit.forklift.repository.ForkliftRepository;
import ust.servicetool.service.root.domain.unit.forklift.service.ForkliftService;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ForkliftServiceImpl implements ForkliftService {

    private final ForkliftRepository forkliftRepository;
    private final ForkliftMapper forkliftMapper;
    private final ManufacturerService manufacturerService;
    private final EquipmentTypeService equipmentTypeService;
    private final ErrorParamMapper errorParamMapper;
    private final HistoryService historyService;
    private final UnitService unitService;
    private final ForkliftComponentService forkliftComponentService;
    private final AuthorizedUserService authorizedUserService;
    private final LocationService locationService;
    private final ContractService contractService;

    @Override
    public Optional<Forklift> findById(Long id) {
        return forkliftRepository.findById(id);
    }

    @Override
    public Forklift getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ForkliftExceptionCode.FORKLIFT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public ForkliftSearchResultDto findAll(ForkliftFilter filter) {
        var user = authorizedUserService.getAuthorizedUser();
        var specification = filter.buildSpecification(user.getId(), user.getCurrentRole());
        var pageable = filter.buildPageable();
        var page = forkliftRepository.findAll(specification, pageable);
        return forkliftMapper.toSearchResultDto(page, pageable.getPageNumber() + 1, page.getTotalPages(),
                page.getTotalElements());
    }

    @Override
    public List<Forklift> findAllByIds(Iterable<Long> ids) {
        return forkliftRepository.findAllById(ids);
    }

    @Override
    public List<Forklift> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(ForkliftExceptionCode.FORKLIFT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    @Transactional
    public Forklift create(ForkliftDto forkliftDto) {
        checkCreationPossibility(forkliftDto);
        var forklift = forkliftMapper.toEntity(forkliftDto);
        enrichWithModels(forklift, forkliftDto);
        forklift.setDeleted(false);
        var savedForklift = forkliftRepository.save(forklift);
        var newForkliftHistoryDto = forkliftMapper.toHistoryDto(savedForklift);
        historyService.createHistoryForNewEntity(newForkliftHistoryDto, savedForklift.getId(),
                HistoryEntityType.FORKLIFT, HistoryAction.CREATE_FORKLIFT);
        createAddNewForkliftToContractHistory(savedForklift, savedForklift.getContract(), newForkliftHistoryDto);
        return savedForklift;
    }

    @Override
    @Transactional
    public Forklift update(Long id, ForkliftDto forkliftDto) {
        checkUpdatePossibility(forkliftDto, id);
        var forklift = getByIdOrThrow(id);
        var oldContract = forklift.getContract();
        var oldForkliftHistoryDto = forkliftMapper.toHistoryDto(forklift);
        forkliftMapper.update(forklift, forkliftDto);
        enrichWithModels(forklift, forkliftDto);
        var savedForklift = forkliftRepository.save(forklift);
        var newForkliftHistoryDto = forkliftMapper.toHistoryDto(savedForklift);
        historyService.createHistoryForUpdatedEntity(oldForkliftHistoryDto, newForkliftHistoryDto,
                savedForklift.getId(), HistoryEntityType.FORKLIFT, HistoryAction.UPDATE_FORKLIFT);
        createChangeForkliftContractHistory(savedForklift, oldContract, savedForklift.getContract(),
                oldForkliftHistoryDto, newForkliftHistoryDto);
        return savedForklift;
    }

    @Override
    @Transactional
    public Forklift attachComponents(Long id, ForkliftFullInfoDto forkliftDto) {
        var forklift = getByIdOrThrow(id);
        var oldForkliftHistoryDto = forkliftMapper.toHistoryDto(forklift);
        var oldComponentsList = new ArrayList<>(forklift.getComponents());
        enrichWithComponents(forklift, forkliftDto.getComponents());
        var savedForklift = forkliftRepository.save(forklift);
        var newForkliftHistoryDto = forkliftMapper.toHistoryDto(savedForklift);
        historyService.createHistoryForUpdatedEntity(oldForkliftHistoryDto, newForkliftHistoryDto,
                savedForklift.getId(), HistoryEntityType.FORKLIFT, HistoryAction.ATTACH_COMPONENTS_TO_FORKLIFT);
        createAttachComponentsToForkliftHistoryForComponents(oldForkliftHistoryDto, newForkliftHistoryDto,
                savedForklift.getId(), oldComponentsList, savedForklift.getComponents());
        return savedForklift;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var forklift = getByIdOrThrow(id);
        var contract = forklift.getContract();
        var oldForkliftHistoryDto = forkliftMapper.toHistoryDto(forklift);
        forklift.setContract(null);
        forklift.setDeleted(true);
        var savedForklift = forkliftRepository.save(forklift);
        var newForkliftHistoryDto = forkliftMapper.toHistoryDto(savedForklift);
        historyService.createHistoryForDeletedEntity(oldForkliftHistoryDto, newForkliftHistoryDto,
                savedForklift.getId(), HistoryEntityType.FORKLIFT, HistoryAction.DELETE_FORKLIFT);
        createRemoveDeletedForkliftFromContractHistory(savedForklift, contract,
                oldForkliftHistoryDto, newForkliftHistoryDto);
        // TODO remove from forklift component?
    }

    private void checkCreationPossibility(ForkliftDto forkliftDto) {
        unitService.checkSerialNumberExistence(forkliftDto.getSerialNumber());
    }

    private void checkUpdatePossibility(ForkliftDto forkliftDto, Long id) {
        unitService.checkSerialNumberExistence(forkliftDto.getSerialNumber(), id);
    }

    private void checkForkliftComponentsAvailability(Forklift forklift, List<ForkliftComponent> forkliftComponents) {
        CollectionUtils.emptyIfNull(forkliftComponents).stream()
                .filter(component -> component.getForklift() != null)
                .filter(component -> !Objects.equals(forklift.getId(), component.getForklift().getId()))
                .findFirst()
                .ifPresent(component -> {
                    throw new ValidationException(ForkliftExceptionCode.COMPONENT_IS_ALREADY_USED,
                            errorParamMapper.mapToParamDto(component),
                            errorParamMapper.mapToParamDto(component.getForklift()));
                });
    }

    private void enrichWithModels(Forklift forklift, ForkliftDto forkliftDto) {
        var manufacturer = manufacturerService.getByIdOrThrow(forkliftDto.getManufacturer().getId());
        var equipmentType = equipmentTypeService.getByIdOrThrow(forkliftDto.getEquipmentType().getId());
        var location = locationService.getByIdOrThrow(forkliftDto.getLocation().getId());
        var contract = Optional.ofNullable(forkliftDto.getContract())
                .map(ContractBaseInfoDto::getId)
                .flatMap(contractService::findById)
                .orElse(null);
        forklift.setManufacturer(manufacturer);
        forklift.setEquipmentType(equipmentType);
        forklift.setLocation(location);
        forklift.setContract(contract);
    }

    private void enrichWithComponents(Forklift forklift, List<ForkliftComponentDto> forkliftComponentDtos) {
        var forkliftComponentIds = CollectionUtils.emptyIfNull(forkliftComponentDtos).stream()
                .map(UnitDto::getId)
                .collect(Collectors.toSet());
        var forkliftComponents = forkliftComponentService.getAllByIdsOrThrow(forkliftComponentIds);
        checkForkliftComponentsAvailability(forklift, forkliftComponents);
        forklift.getComponents().clear();
        forklift.getComponents().addAll(forkliftComponents);
    }

    private void createAttachComponentsToForkliftHistoryForComponents(ForkliftHistoryDto oldForkliftHistoryDto,
                                                                      ForkliftHistoryDto newForkliftHistoryDto,
                                                                      Long forkliftId,
                                                                      List<ForkliftComponent> oldComponentsList,
                                                                      List<ForkliftComponent> newComponentsList) {
        var oldComponentsMap = oldComponentsList.stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        var newComponentsMap = newComponentsList.stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        oldComponentsList.stream()
                .filter(oldComponent -> !newComponentsMap.containsKey(oldComponent.getId()))
                .forEach(component -> historyService.createHistoryForUpdatedLinkedEntity(
                        oldForkliftHistoryDto, newForkliftHistoryDto,
                        component.getId(), HistoryEntityType.FORKLIFT_COMPONENT,
                        forkliftId, HistoryEntityType.FORKLIFT, HistoryAction.DETACH_COMPONENT_FROM_FORKLIFT));
        newComponentsList.stream()
                .filter(newComponent -> !oldComponentsMap.containsKey(newComponent.getId()))
                .forEach(component -> historyService.createHistoryForUpdatedLinkedEntity(
                        oldForkliftHistoryDto, newForkliftHistoryDto,
                        component.getId(), HistoryEntityType.FORKLIFT_COMPONENT,
                        forkliftId, HistoryEntityType.FORKLIFT, HistoryAction.ATTACH_COMPONENT_TO_FORKLIFT));
    }

    private void createChangeForkliftContractHistory(Forklift forklift, Contract oldContract, Contract newContract,
                                                     ForkliftHistoryDto oldForkliftHistoryDto,
                                                     ForkliftHistoryDto newForkliftHistoryDto) {
        var oldContractId = Optional.ofNullable(oldContract)
                .map(Contract::getId)
                .orElse(null);
        var newContractId = Optional.ofNullable(newContract)
                .map(Contract::getId)
                .orElse(null);
        if (Objects.equals(oldContractId, newContractId)) {
            return;
        }
        if (oldContract != null) {
            historyService.createHistoryForUpdatedLinkedEntity(oldForkliftHistoryDto, newForkliftHistoryDto,
                    oldContract.getId(), HistoryEntityType.CONTRACT,
                    forklift.getId(), HistoryEntityType.FORKLIFT,
                    HistoryAction.DETACH_FORKLIFT_FROM_CONTRACT);
        }
        if (newContract != null) {
            historyService.createHistoryForUpdatedLinkedEntity(oldForkliftHistoryDto, newForkliftHistoryDto,
                    newContract.getId(), HistoryEntityType.CONTRACT,
                    forklift.getId(), HistoryEntityType.FORKLIFT,
                    HistoryAction.ATTACH_FORKLIFT_TO_CONTRACT);
        }
    }

    private void createAddNewForkliftToContractHistory(Forklift forklift, Contract contract,
                                                       ForkliftHistoryDto newForkliftHistoryDto) {
        if (contract == null) {
            return;
        }
        historyService.createHistoryForNewLinkedEntity(newForkliftHistoryDto,
                contract.getId(), HistoryEntityType.CONTRACT,
                forklift.getId(), HistoryEntityType.FORKLIFT,
                HistoryAction.ATTACH_FORKLIFT_TO_CONTRACT);
    }

    private void createRemoveDeletedForkliftFromContractHistory(Forklift forklift, Contract contract,
                                                                ForkliftHistoryDto oldForkliftHistoryDto,
                                                                ForkliftHistoryDto newForkliftHistoryDto) {
        if (contract == null) {
            return;
        }
        historyService.createHistoryForDeletedLinkedEntity(oldForkliftHistoryDto, newForkliftHistoryDto,
                contract.getId(), HistoryEntityType.CONTRACT,
                forklift.getId(), HistoryEntityType.FORKLIFT,
                HistoryAction.DETACH_FORKLIFT_FROM_CONTRACT);
    }
}
