package ust.servicetool.service.root.domain.unit.truck.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.dto.ContractBaseInfoDto;
import ust.servicetool.service.root.domain.contract.service.ContractService;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldUpdateService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.general.service.EquipmentTypeService;
import ust.servicetool.service.root.domain.general.service.ModelService;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.service.LocationService;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentDto;
import ust.servicetool.service.root.domain.unit.attachment.service.AttachmentService;
import ust.servicetool.service.root.domain.unit.dto.UnitDto;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckFullInfoDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckHistoryDto;
import ust.servicetool.service.root.domain.unit.truck.exception.code.TruckExceptionCode;
import ust.servicetool.service.root.domain.unit.truck.filter.TruckFilter;
import ust.servicetool.service.root.domain.unit.truck.mapper.TruckMapper;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.unit.truck.service.TruckService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TruckServiceImpl implements TruckService {

    private final TruckRepository truckRepository;
    private final TruckMapper truckMapper;
    private final ModelService modelService;
    private final EquipmentTypeService equipmentTypeService;
    private final ErrorParamMapper errorParamMapper;
    private final HistoryService historyService;
    private final UnitService unitService;
    private final AttachmentService attachmentService;
    private final AuthorizedUserService authorizedUserService;
    private final LocationService locationService;
    private final ContractService contractService;
    private final CustomFieldUpdateService customFieldUpdateService;

    @Override
    public Optional<Truck> findById(Long id) {
        return truckRepository.findById(id);
    }

    @Override
    public Truck getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(TruckExceptionCode.TRUCK_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public Page<Truck> findAll(TruckFilter filter) {
        var user = authorizedUserService.getAuthorizedUser();
        var specification = filter.buildSpecificationWithSort(user.getId(), user.getCurrentRole());
        var pageable = filter.buildPageable();
        return truckRepository.findAll(specification, pageable);
    }

    @Override
    public List<Truck> findAllByIds(Iterable<Long> ids) {
        return truckRepository.findAllById(ids);
    }

    @Override
    public List<Truck> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(TruckExceptionCode.TRUCK_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    @Transactional
    public Truck create(TruckDto truckDto) {
        checkCreationPossibility(truckDto);
        var truck = truckMapper.toEntity(truckDto);
        enrichWithModels(truck, truckDto);
        truck.setDeleted(false);
        var savedTruck = truckRepository.save(truck);
        var newTruckHistoryDto = truckMapper.toHistoryDto(savedTruck);
        historyService.createHistoryForNewEntity(newTruckHistoryDto, savedTruck.getId(),
                HistoryEntityType.TRUCK, HistoryAction.CREATE_TRUCK);
        createAddNewTruckToContractHistory(savedTruck, savedTruck.getContract(), newTruckHistoryDto);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.UNIT, savedTruck, truckDto.getCustomFields());
        return savedTruck;
    }

    @Override
    @Transactional
    public Truck update(Long id, TruckDto truckDto) {
        checkUpdatePossibility(truckDto, id);
        var truck = getByIdOrThrow(id);
        var oldContract = truck.getContract();
        var oldTruckHistoryDto = truckMapper.toHistoryDto(truck);
        truckMapper.update(truck, truckDto);
        enrichWithModels(truck, truckDto);
        var savedTruck = truckRepository.save(truck);
        var newTruckHistoryDto = truckMapper.toHistoryDto(savedTruck);
        historyService.createHistoryForUpdatedEntity(oldTruckHistoryDto, newTruckHistoryDto, savedTruck.getId(),
                HistoryEntityType.TRUCK, HistoryAction.UPDATE_TRUCK);
        createChangeTruckContractHistory(savedTruck, oldContract, savedTruck.getContract(),
                oldTruckHistoryDto, newTruckHistoryDto);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.UNIT, savedTruck, truckDto.getCustomFields());
        return savedTruck;
    }

    @Override
    @Transactional
    public Truck attachAttachments(Long id, TruckFullInfoDto truckDto) {
        var truck = getByIdOrThrow(id);
        var oldTruckHistoryDto = truckMapper.toHistoryDto(truck);
        var oldAttachmentsList = new ArrayList<>(truck.getAttachments());
        enrichWithAttachments(truck, truckDto.getAttachments());
        var savedTruck = truckRepository.save(truck);
        var newTruckHistoryDto = truckMapper.toHistoryDto(savedTruck);
        historyService.createHistoryForUpdatedEntity(oldTruckHistoryDto, newTruckHistoryDto, savedTruck.getId(),
                HistoryEntityType.TRUCK, HistoryAction.ATTACH_ATTACHMENTS_TO_TRUCK);
        createAttachAttachmentsToTruckHistoryForAttachments(oldTruckHistoryDto, newTruckHistoryDto, savedTruck.getId(),
                oldAttachmentsList, savedTruck.getAttachments());
        return savedTruck;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var truck = getByIdOrThrow(id);
        var contract = truck.getContract();
        var oldTruckHistoryDto = truckMapper.toHistoryDto(truck);
        truck.setContract(null);
        truck.setDeleted(true);
        var savedTruck = truckRepository.save(truck);
        var newTruckHistoryDto = truckMapper.toHistoryDto(savedTruck);
        historyService.createHistoryForDeletedEntity(oldTruckHistoryDto, newTruckHistoryDto, savedTruck.getId(),
                HistoryEntityType.TRUCK, HistoryAction.DELETE_TRUCK);
        createRemoveDeletedTruckFromContractHistory(savedTruck, contract,
                oldTruckHistoryDto, newTruckHistoryDto);
        // TODO remove from truck attachment?
    }

    private void checkCreationPossibility(TruckDto truckDto) {
        unitService.checkSerialNumberExistence(truckDto.getSerialNumber());
    }

    private void checkUpdatePossibility(TruckDto truckDto, Long id) {
        unitService.checkSerialNumberExistence(truckDto.getSerialNumber(), id);
    }

    private void checkTruckAttachmentsAvailability(Truck truck, List<Attachment> attachments) {
        CollectionUtils.emptyIfNull(attachments).stream()
                .filter(attachment -> attachment.getTruck() != null)
                .filter(attachment -> !Objects.equals(truck.getId(), attachment.getTruck().getId()))
                .findFirst()
                .ifPresent(attachment -> {
                    throw new ValidationException(TruckExceptionCode.ATTACHMENT_IS_ALREADY_USED,
                            errorParamMapper.mapToParamDto(attachment),
                            errorParamMapper.mapToParamDto(attachment.getTruck()));
                });
    }

    private void enrichWithModels(Truck truck, TruckDto truckDto) {
        var model = modelService.getOrCreateForUnitType(truckDto.getModel(), UnitType.TRUCK);
        var equipmentType = equipmentTypeService.getByIdOrThrow(truckDto.getEquipmentType().getId());
        var location = locationService.getByIdOrThrow(truckDto.getLocation().getId());
        var contract = Optional.ofNullable(truckDto.getContract())
                .map(ContractBaseInfoDto::getId)
                .map(contractService::getByIdOrThrow)
                .orElse(null);
        var contractOrLocationChanged = isChanged(truck.getContract(), contract)
                || isChanged(truck.getLocation(), location);
        truck.setModel(model);
        truck.setEquipmentType(equipmentType);
        truck.setLocation(location);
        truck.setContract(contract);
        if (contract != null && contractOrLocationChanged) {
            contractService.checkUnitCanBeAttached(contract, truck);
        }
    }

    private static boolean isChanged(BaseEntity oldEntity, BaseEntity newEntity) {
        var oldId = Optional.ofNullable(oldEntity).map(BaseEntity::getId).orElse(null);
        var newId = Optional.ofNullable(newEntity).map(BaseEntity::getId).orElse(null);
        return !Objects.equals(oldId, newId);
    }

    private void enrichWithAttachments(Truck truck, List<AttachmentDto> attachmentDtos) {
        var attachmentIds = CollectionUtils.emptyIfNull(attachmentDtos).stream()
                .map(UnitDto::getId)
                .collect(Collectors.toSet());
        var attachments = attachmentService.getAllByIdsOrThrow(attachmentIds);
        checkTruckAttachmentsAvailability(truck, attachments);
        truck.getAttachments().clear();
        truck.getAttachments().addAll(attachments);
    }

    private void createAttachAttachmentsToTruckHistoryForAttachments(TruckHistoryDto oldTruckHistoryDto,
                                                                     TruckHistoryDto newTruckHistoryDto,
                                                                     Long truckId,
                                                                     List<Attachment> oldAttachmentsList,
                                                                     List<Attachment> newAttachmentsList) {
        var oldAttachmentsMap = oldAttachmentsList.stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        var newAttachmentsMap = newAttachmentsList.stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        oldAttachmentsList.stream()
                .filter(oldAttachment -> !newAttachmentsMap.containsKey(oldAttachment.getId()))
                .forEach(attachment -> historyService.createHistoryForUpdatedLinkedEntity(
                        oldTruckHistoryDto, newTruckHistoryDto,
                        attachment.getId(), HistoryEntityType.ATTACHMENT,
                        truckId, HistoryEntityType.TRUCK, HistoryAction.DETACH_ATTACHMENT_FROM_TRUCK));
        newAttachmentsList.stream()
                .filter(newAttachment -> !oldAttachmentsMap.containsKey(newAttachment.getId()))
                .forEach(attachment -> historyService.createHistoryForUpdatedLinkedEntity(
                        oldTruckHistoryDto, newTruckHistoryDto,
                        attachment.getId(), HistoryEntityType.ATTACHMENT,
                        truckId, HistoryEntityType.TRUCK, HistoryAction.ATTACH_ATTACHMENT_TO_TRUCK));
    }

    private void createChangeTruckContractHistory(Truck truck, Contract oldContract, Contract newContract,
                                                  TruckHistoryDto oldTruckHistoryDto,
                                                  TruckHistoryDto newTruckHistoryDto) {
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
            historyService.createHistoryForUpdatedLinkedEntity(oldTruckHistoryDto, newTruckHistoryDto,
                    oldContract.getId(), HistoryEntityType.CONTRACT,
                    truck.getId(), HistoryEntityType.TRUCK,
                    HistoryAction.DETACH_TRUCK_FROM_CONTRACT);
        }
        if (newContract != null) {
            historyService.createHistoryForUpdatedLinkedEntity(oldTruckHistoryDto, newTruckHistoryDto,
                    newContract.getId(), HistoryEntityType.CONTRACT,
                    truck.getId(), HistoryEntityType.TRUCK,
                    HistoryAction.ATTACH_TRUCK_TO_CONTRACT);
        }
    }

    private void createAddNewTruckToContractHistory(Truck truck, Contract contract,
                                                    TruckHistoryDto newTruckHistoryDto) {
        if (contract == null) {
            return;
        }
        historyService.createHistoryForNewLinkedEntity(newTruckHistoryDto,
                contract.getId(), HistoryEntityType.CONTRACT,
                truck.getId(), HistoryEntityType.TRUCK,
                HistoryAction.ATTACH_TRUCK_TO_CONTRACT);
    }

    private void createRemoveDeletedTruckFromContractHistory(Truck truck, Contract contract,
                                                             TruckHistoryDto oldTruckHistoryDto,
                                                             TruckHistoryDto newTruckHistoryDto) {
        if (contract == null) {
            return;
        }
        historyService.createHistoryForDeletedLinkedEntity(oldTruckHistoryDto, newTruckHistoryDto,
                contract.getId(), HistoryEntityType.CONTRACT,
                truck.getId(), HistoryEntityType.TRUCK,
                HistoryAction.DETACH_TRUCK_FROM_CONTRACT);
    }
}
