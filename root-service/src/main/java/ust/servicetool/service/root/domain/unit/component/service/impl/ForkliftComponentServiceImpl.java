package ust.servicetool.service.root.domain.unit.component.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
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
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentHistoryDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentSearchResultDto;
import ust.servicetool.service.root.domain.unit.component.exception.code.ForkliftComponentExceptionCode;
import ust.servicetool.service.root.domain.unit.component.filter.ForkliftComponentFilter;
import ust.servicetool.service.root.domain.unit.component.mapper.ForkliftComponentMapper;
import ust.servicetool.service.root.domain.unit.component.repository.ForkliftComponentRepository;
import ust.servicetool.service.root.domain.unit.component.service.ForkliftComponentService;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ForkliftComponentServiceImpl implements ForkliftComponentService {

    private final ForkliftComponentRepository forkliftComponentRepository;
    private final ForkliftComponentMapper forkliftComponentMapper;
    private final ManufacturerService manufacturerService;
    private final EquipmentTypeService equipmentTypeService;
    private final ErrorParamMapper errorParamMapper;
    private final HistoryService historyService;
    private final UnitService unitService;
    private final AuthorizedUserService authorizedUserService;
    private final LocationService locationService;
    private final ContractService contractService;

    @Override
    public Optional<ForkliftComponent> findById(Long id) {
        return forkliftComponentRepository.findById(id);
    }

    @Override
    public ForkliftComponent getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ForkliftComponentExceptionCode.FORKLIFT_COMPONENT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public ForkliftComponentSearchResultDto findAll(ForkliftComponentFilter filter) {
        var user = authorizedUserService.getAuthorizedUser();
        var specification = filter.buildSpecification(user.getId(), user.getCurrentRole());
        var pageable = filter.buildPageable();
        var page = forkliftComponentRepository.findAll(specification, pageable);
        return forkliftComponentMapper.toSearchResultDto(page, pageable.getPageNumber() + 1, page.getTotalPages(),
                page.getTotalElements());
    }

    @Override
    public List<ForkliftComponent> findAllByIds(Iterable<Long> ids) {
        return forkliftComponentRepository.findAllById(ids);
    }

    @Override
    public List<ForkliftComponent> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(ForkliftComponentExceptionCode.FORKLIFT_COMPONENT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    @Transactional
    public ForkliftComponent create(ForkliftComponentDto forkliftComponentDto) {
        checkCreationPossibility(forkliftComponentDto);
        var forkliftComponent = forkliftComponentMapper.toEntity(forkliftComponentDto);
        enrichWithModels(forkliftComponent, forkliftComponentDto);
        forkliftComponent.setDeleted(false);
        var savedForkliftComponent = forkliftComponentRepository.save(forkliftComponent);
        var newForkliftComponentHistoryDto = forkliftComponentMapper.toHistoryDto(savedForkliftComponent);
        historyService.createHistoryForNewEntity(newForkliftComponentHistoryDto, savedForkliftComponent.getId(),
                HistoryEntityType.FORKLIFT_COMPONENT, HistoryAction.CREATE_FORKLIFT_COMPONENT);
        createAddNewForkliftToContractHistory(savedForkliftComponent, savedForkliftComponent.getContract(),
                newForkliftComponentHistoryDto);
        return savedForkliftComponent;
    }

    @Override
    @Transactional
    public ForkliftComponent update(Long id, ForkliftComponentDto forkliftComponentDto) {
        checkUpdatePossibility(forkliftComponentDto, id);
        var forkliftComponent = getByIdOrThrow(id);
        var oldContract = forkliftComponent.getContract();
        var oldForkliftComponentHistoryDto = forkliftComponentMapper.toHistoryDto(forkliftComponent);
        forkliftComponentMapper.update(forkliftComponent, forkliftComponentDto);
        enrichWithModels(forkliftComponent, forkliftComponentDto);
        var savedForkliftComponent = forkliftComponentRepository.save(forkliftComponent);
        var newForkliftComponentHistoryDto = forkliftComponentMapper.toHistoryDto(savedForkliftComponent);
        historyService.createHistoryForUpdatedEntity(oldForkliftComponentHistoryDto, newForkliftComponentHistoryDto,
                savedForkliftComponent.getId(), HistoryEntityType.FORKLIFT_COMPONENT,
                HistoryAction.UPDATE_FORKLIFT_COMPONENT);
        createChangeForkliftContractHistory(savedForkliftComponent, oldContract, savedForkliftComponent.getContract(),
                oldForkliftComponentHistoryDto, newForkliftComponentHistoryDto);
        return savedForkliftComponent;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var forkliftComponent = getByIdOrThrow(id);
        var contract = forkliftComponent.getContract();
        var oldForkliftComponentHistoryDto = forkliftComponentMapper.toHistoryDto(forkliftComponent);
        forkliftComponent.setDeleted(true);
        var savedForkliftComponent = forkliftComponentRepository.save(forkliftComponent);
        var newForkliftComponentHistoryDto = forkliftComponentMapper.toHistoryDto(savedForkliftComponent);
        historyService.createHistoryForDeletedEntity(oldForkliftComponentHistoryDto, newForkliftComponentHistoryDto,
                savedForkliftComponent.getId(), HistoryEntityType.FORKLIFT_COMPONENT,
                HistoryAction.DELETE_FORKLIFT_COMPONENT);
        createRemoveDeletedForkliftFromContractHistory(forkliftComponent, contract,
                oldForkliftComponentHistoryDto, newForkliftComponentHistoryDto);
        // TODO remove from forklift component?
    }

    private void checkCreationPossibility(ForkliftComponentDto forkliftComponentDto) {
        unitService.checkSerialNumberExistence(forkliftComponentDto.getSerialNumber());
    }

    private void checkUpdatePossibility(ForkliftComponentDto forkliftComponentDto, Long id) {
        unitService.checkSerialNumberExistence(forkliftComponentDto.getSerialNumber(), id);
    }

    private void enrichWithModels(ForkliftComponent forkliftComponent, ForkliftComponentDto forkliftComponentDto) {
        var manufacturer = manufacturerService.getByIdOrThrow(forkliftComponentDto.getManufacturer().getId());
        var equipmentType = equipmentTypeService.getByIdOrThrow(forkliftComponentDto.getEquipmentType().getId());
        var location = locationService.getByIdOrThrow(forkliftComponentDto.getLocation().getId());
        var contract = Optional.ofNullable(forkliftComponentDto.getContract())
                .map(ContractBaseInfoDto::getId)
                .flatMap(contractService::findById)
                .orElse(null);
        forkliftComponent.setManufacturer(manufacturer);
        forkliftComponent.setEquipmentType(equipmentType);
        forkliftComponent.setLocation(location);
        forkliftComponent.setContract(contract);
    }

    private void createChangeForkliftContractHistory(ForkliftComponent forkliftComponent,
                                                     Contract oldContract, Contract newContract,
                                                     ForkliftComponentHistoryDto oldForkliftComponentHistoryDto,
                                                     ForkliftComponentHistoryDto newForkliftComponentHistoryDto) {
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
            historyService.createHistoryForUpdatedLinkedEntity(oldForkliftComponentHistoryDto, newForkliftComponentHistoryDto,
                    oldContract.getId(), HistoryEntityType.CONTRACT,
                    forkliftComponent.getId(), HistoryEntityType.FORKLIFT_COMPONENT,
                    HistoryAction.DETACH_FORKLIFT_COMPONENT_FROM_CONTRACT);
        }
        if (newContract != null) {
            historyService.createHistoryForUpdatedLinkedEntity(oldForkliftComponentHistoryDto, newForkliftComponentHistoryDto,
                    newContract.getId(), HistoryEntityType.CONTRACT,
                    forkliftComponent.getId(), HistoryEntityType.FORKLIFT_COMPONENT,
                    HistoryAction.ATTACH_FORKLIFT_COMPONENT_TO_CONTRACT);
        }
    }

    private void createAddNewForkliftToContractHistory(ForkliftComponent forkliftComponent, Contract contract,
                                                       ForkliftComponentHistoryDto newForkliftComponentHistoryDto) {
        if (contract == null) {
            return;
        }
        historyService.createHistoryForNewLinkedEntity(newForkliftComponentHistoryDto,
                contract.getId(), HistoryEntityType.CONTRACT,
                forkliftComponent.getId(), HistoryEntityType.FORKLIFT_COMPONENT,
                HistoryAction.ATTACH_FORKLIFT_COMPONENT_TO_CONTRACT);
    }

    private void createRemoveDeletedForkliftFromContractHistory(ForkliftComponent forkliftComponent, Contract contract,
                                                                ForkliftComponentHistoryDto oldForkliftComponentHistoryDto,
                                                                ForkliftComponentHistoryDto newForkliftComponentHistoryDto) {
        if (contract == null) {
            return;
        }
        historyService.createHistoryForDeletedLinkedEntity(oldForkliftComponentHistoryDto, newForkliftComponentHistoryDto,
                contract.getId(), HistoryEntityType.CONTRACT,
                forkliftComponent.getId(), HistoryEntityType.FORKLIFT_COMPONENT,
                HistoryAction.DETACH_FORKLIFT_COMPONENT_FROM_CONTRACT);
    }
}
