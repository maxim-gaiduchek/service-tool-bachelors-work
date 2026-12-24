package ust.servicetool.service.root.domain.unit.attachment.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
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
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentHistoryDto;
import ust.servicetool.service.root.domain.unit.attachment.exception.code.AttachmentExceptionCode;
import ust.servicetool.service.root.domain.unit.attachment.filter.AttachmentFilter;
import ust.servicetool.service.root.domain.unit.attachment.mapper.AttachmentMapper;
import ust.servicetool.service.root.domain.unit.attachment.repository.AttachmentRepository;
import ust.servicetool.service.root.domain.unit.attachment.service.AttachmentService;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl implements AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final AttachmentMapper attachmentMapper;
    private final ModelService modelService;
    private final EquipmentTypeService equipmentTypeService;
    private final ErrorParamMapper errorParamMapper;
    private final HistoryService historyService;
    private final UnitService unitService;
    private final AuthorizedUserService authorizedUserService;
    private final LocationService locationService;
    private final ContractService contractService;
    private final CustomFieldUpdateService customFieldUpdateService;

    @Override
    public Optional<Attachment> findById(Long id) {
        return attachmentRepository.findById(id);
    }

    @Override
    public Attachment getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(AttachmentExceptionCode.ATTACHMENT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public Page<Attachment> findAll(AttachmentFilter filter) {
        var user = authorizedUserService.getAuthorizedUser();
        var specification = filter.buildSpecificationWithSort(user.getId(), user.getCurrentRole());
        var pageable = filter.buildPageable();
        return attachmentRepository.findAll(specification, pageable);
    }

    @Override
    public List<Attachment> findAllByIds(Iterable<Long> ids) {
        return attachmentRepository.findAllById(ids);
    }

    @Override
    public List<Attachment> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(AttachmentExceptionCode.ATTACHMENT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    @Transactional
    public Attachment create(AttachmentDto attachmentDto) {
        checkCreationPossibility(attachmentDto);
        var attachment = attachmentMapper.toEntity(attachmentDto);
        enrichWithModels(attachment, attachmentDto);
        attachment.setDeleted(false);
        var savedAttachment = attachmentRepository.save(attachment);
        var newAttachmentHistoryDto = attachmentMapper.toHistoryDto(savedAttachment);
        historyService.createHistoryForNewEntity(newAttachmentHistoryDto, savedAttachment.getId(),
                HistoryEntityType.ATTACHMENT, HistoryAction.CREATE_ATTACHMENT);
        createAddNewTruckToContractHistory(savedAttachment, savedAttachment.getContract(),
                newAttachmentHistoryDto);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.UNIT, savedAttachment,
                attachmentDto.getCustomFields());
        return savedAttachment;
    }

    @Override
    @Transactional
    public Attachment update(Long id, AttachmentDto attachmentDto) {
        checkUpdatePossibility(attachmentDto, id);
        var attachment = getByIdOrThrow(id);
        var oldContract = attachment.getContract();
        var oldAttachmentHistoryDto = attachmentMapper.toHistoryDto(attachment);
        attachmentMapper.update(attachment, attachmentDto);
        enrichWithModels(attachment, attachmentDto);
        var savedAttachment = attachmentRepository.save(attachment);
        var newAttachmentHistoryDto = attachmentMapper.toHistoryDto(savedAttachment);
        historyService.createHistoryForUpdatedEntity(oldAttachmentHistoryDto, newAttachmentHistoryDto,
                savedAttachment.getId(), HistoryEntityType.ATTACHMENT, HistoryAction.UPDATE_ATTACHMENT);
        createChangeTruckContractHistory(savedAttachment, oldContract, savedAttachment.getContract(),
                oldAttachmentHistoryDto, newAttachmentHistoryDto);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.UNIT, savedAttachment,
                attachmentDto.getCustomFields());
        return savedAttachment;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var attachment = getByIdOrThrow(id);
        var contract = attachment.getContract();
        var oldAttachmentHistoryDto = attachmentMapper.toHistoryDto(attachment);
        attachment.setDeleted(true);
        var savedAttachment = attachmentRepository.save(attachment);
        var newAttachmentHistoryDto = attachmentMapper.toHistoryDto(savedAttachment);
        historyService.createHistoryForDeletedEntity(oldAttachmentHistoryDto, newAttachmentHistoryDto,
                savedAttachment.getId(), HistoryEntityType.ATTACHMENT, HistoryAction.DELETE_ATTACHMENT);
        createRemoveDeletedTruckFromContractHistory(attachment, contract,
                oldAttachmentHistoryDto, newAttachmentHistoryDto);
        // TODO remove from truck component?
    }

    private void checkCreationPossibility(AttachmentDto attachmentDto) {
        unitService.checkSerialNumberExistence(attachmentDto.getSerialNumber());
    }

    private void checkUpdatePossibility(AttachmentDto attachmentDto, Long id) {
        unitService.checkSerialNumberExistence(attachmentDto.getSerialNumber(), id);
    }

    private void enrichWithModels(Attachment attachment, AttachmentDto attachmentDto) {
        var model = modelService.getOrCreateForUnitType(attachmentDto.getModel(), UnitType.ATTACHMENT);
        var equipmentType = equipmentTypeService.getByIdOrThrow(attachmentDto.getEquipmentType().getId());
        var location = locationService.getByIdOrThrow(attachmentDto.getLocation().getId());
        var contract = Optional.ofNullable(attachmentDto.getContract())
                .map(ContractBaseInfoDto::getId)
                .map(contractService::getByIdOrThrow)
                .orElse(null);
        var contractOrLocationChanged = isChanged(attachment.getContract(), contract)
                || isChanged(attachment.getLocation(), location);
        attachment.setModel(model);
        attachment.setEquipmentType(equipmentType);
        attachment.setLocation(location);
        attachment.setContract(contract);
        if (contract != null && contractOrLocationChanged) {
            contractService.checkUnitCanBeAttached(contract, attachment);
        }
    }

    private static boolean isChanged(BaseEntity oldEntity, BaseEntity newEntity) {
        var oldId = Optional.ofNullable(oldEntity).map(BaseEntity::getId).orElse(null);
        var newId = Optional.ofNullable(newEntity).map(BaseEntity::getId).orElse(null);
        return !Objects.equals(oldId, newId);
    }

    private void createChangeTruckContractHistory(Attachment attachment,
                                                  Contract oldContract, Contract newContract,
                                                  AttachmentHistoryDto oldAttachmentHistoryDto,
                                                  AttachmentHistoryDto newAttachmentHistoryDto) {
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
            historyService.createHistoryForUpdatedLinkedEntity(oldAttachmentHistoryDto, newAttachmentHistoryDto,
                    oldContract.getId(), HistoryEntityType.CONTRACT,
                    attachment.getId(), HistoryEntityType.ATTACHMENT,
                    HistoryAction.DETACH_ATTACHMENT_FROM_CONTRACT);
        }
        if (newContract != null) {
            historyService.createHistoryForUpdatedLinkedEntity(oldAttachmentHistoryDto, newAttachmentHistoryDto,
                    newContract.getId(), HistoryEntityType.CONTRACT,
                    attachment.getId(), HistoryEntityType.ATTACHMENT,
                    HistoryAction.ATTACH_ATTACHMENT_TO_CONTRACT);
        }
    }

    private void createAddNewTruckToContractHistory(Attachment attachment, Contract contract,
                                                    AttachmentHistoryDto newAttachmentHistoryDto) {
        if (contract == null) {
            return;
        }
        historyService.createHistoryForNewLinkedEntity(newAttachmentHistoryDto,
                contract.getId(), HistoryEntityType.CONTRACT,
                attachment.getId(), HistoryEntityType.ATTACHMENT,
                HistoryAction.ATTACH_ATTACHMENT_TO_CONTRACT);
    }

    private void createRemoveDeletedTruckFromContractHistory(Attachment attachment, Contract contract,
                                                             AttachmentHistoryDto oldAttachmentHistoryDto,
                                                             AttachmentHistoryDto newAttachmentHistoryDto) {
        if (contract == null) {
            return;
        }
        historyService.createHistoryForDeletedLinkedEntity(oldAttachmentHistoryDto, newAttachmentHistoryDto,
                contract.getId(), HistoryEntityType.CONTRACT,
                attachment.getId(), HistoryEntityType.ATTACHMENT,
                HistoryAction.DETACH_ATTACHMENT_FROM_CONTRACT);
    }
}
