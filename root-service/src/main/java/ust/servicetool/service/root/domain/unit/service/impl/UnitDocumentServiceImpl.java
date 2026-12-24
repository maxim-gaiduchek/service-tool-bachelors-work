package ust.servicetool.service.root.domain.unit.service.impl;

import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentAccessType;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.FileUploadExceptionException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.utils.GenerationUtils;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitDocument;
import ust.servicetool.service.root.domain.unit.UnitDocumentMapper;
import ust.servicetool.service.root.domain.unit.UnitDocumentType;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.dto.UnitDocumentDto;
import ust.servicetool.service.root.domain.unit.exception.code.UnitDocumentExceptionCode;
import ust.servicetool.service.root.domain.unit.repository.UnitDocumentRepository;
import ust.servicetool.service.root.domain.unit.service.UnitDocumentService;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import ust.servicetool.service.root.utils.TransactionUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UnitDocumentServiceImpl implements UnitDocumentService {

    private static final String UNIT_DOCUMENT_PATH_TEMPLATE = "units/%s/%d/documents/%s/%s";
    private static final String UNIT_DOCUMENT_DESCRIPTION_TEMPLATE = "Document for %s unit id=%d";

    private final UnitDocumentRepository unitDocumentRepository;
    private final UnitDocumentMapper unitDocumentMapper;
    private final UnitService unitService;
    private final FileStorageService fileStorageService;
    private final ErrorParamMapper errorParamMapper;
    private final HistoryService historyService;

    @Override
    public Optional<UnitDocument> findById(Long id) {
        return unitDocumentRepository.findById(id);
    }

    @Override
    public UnitDocument getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(UnitDocumentExceptionCode.DOCUMENT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public List<UnitDocument> findAllByUnitId(Long id) {
        var unit = unitService.getByIdOrThrow(id);
        return unit.getDocuments();
    }

    @Override
    public List<UnitDocumentDto> findAllWithLinksByUnitId(Long id) {
        var unit = unitService.getByIdOrThrow(id);
        return unit.getDocuments().stream()
                .map(unitDocument -> {
                    var unitDocumentDto = unitDocumentMapper.toDto(unitDocument);
                    if (!UnitDocumentType.DOCUMENT.equals(unitDocument.getType())) {
                        return unitDocumentDto;
                    }
                    var objectName = unitDocument.getDocument().getS3ObjectName();
                    var documentLink = fileStorageService.getLink(objectName);
                    unitDocumentDto.setLink(documentLink);
                    return unitDocumentDto;
                })
                .toList();
    }

    @Override
    @Transactional
    public UnitDocument create(Long unitId, MultipartFile file, UnitDocumentDto unitDocumentDto) {
        checkCreationPossibility(file, unitDocumentDto);
        var unit = unitService.getByIdOrThrow(unitId);
        var unitDocument = unitDocumentMapper.toEntity(unitDocumentDto);
        enrichWithDocumentOrLink(unitDocument, file, unit);
        unitDocument.setUnit(unit);
        var savedUnitDocument = unitDocumentRepository.save(unitDocument);
        unit.getDocuments().add(savedUnitDocument);
        findDocumentHistoryType(unit).ifPresent(type -> historyService.createHistoryForNewLinkedEntity(
                unitDocumentMapper.toHistoryDto(savedUnitDocument), unit.getId(), type.getEntityType(),
                savedUnitDocument.getId(), HistoryEntityType.UNIT_DOCUMENT, type.getCreateAction()));
        return savedUnitDocument;
    }

    private void checkCreationPossibility(MultipartFile file, UnitDocumentDto unitDocumentDto) {
        if (file == null && unitDocumentDto.getLink() == null) {
            throw new ValidationException(UnitDocumentExceptionCode.FILE_AND_LINK_ARE_NULL);
        }
    }

    private void enrichWithDocumentOrLink(UnitDocument unitDocument, MultipartFile file, Unit unit) {
        if (file == null) {
            unitDocument.setType(UnitDocumentType.LINK);
            unitDocument.setDocument(null);
            return;
        }
        var document = loadFile(file, unit);
        unitDocument.setType(UnitDocumentType.DOCUMENT);
        unitDocument.setDocument(document);
        unitDocument.setLink(null);
    }

    private Document loadFile(MultipartFile file, Unit unit) {
        try {
            var fileName = file.getOriginalFilename();
            var unitType = unit.getType();
            var path = UNIT_DOCUMENT_PATH_TEMPLATE.formatted(unitType.getDocumentFolderName(), unit.getId(),
                    GenerationUtils.generateRandomFolderName(), fileName);
            var description = UNIT_DOCUMENT_DESCRIPTION_TEMPLATE.formatted(unitType.getDescriptionName(), unit.getId());
            var size = file.getSize();
            var contentType = file.getContentType();
            var objectName = fileStorageService.upload(file.getInputStream(), size, contentType, DocumentType.FILE,
                    path);
            TransactionUtils.runAfterRollback(() -> deleteUploadedFile(objectName));
            return buildDocument(fileName, size, description, objectName, contentType);
        } catch (Exception e) {
            log.error("Error occurred while uploading unit document file", e);
            throw new FileUploadExceptionException(UnitDocumentExceptionCode.FILE_UPLOAD_ERROR);
        }
    }

    private Document buildDocument(String fileName, long size, String description, String objectName,
                                   String contentType) {
        return Document.builder()
                .name(fileName)
                .fileName(fileName)
                .size(size)
                .description(description)
                .s3ObjectName(objectName)
                .contentType(contentType)
                .documentType(DocumentType.FILE)
                .accessType(DocumentAccessType.PUBLIC_DOWNLOAD)
                .build();
    }

    private void deleteUploadedFile(String objectName) {
        try {
            fileStorageService.delete(objectName);
        } catch (Exception e) {
            log.error("Uploaded unit document file was not deleted after rollback", e);
        }
    }

    @Override
    @Transactional
    public void delete(Long unitDocumentId) {
        var document = getByIdOrThrow(unitDocumentId);
        var unit = document.getUnit();
        var oldDocumentHistoryDto = unitDocumentMapper.toHistoryDto(document);
        unitDocumentRepository.delete(document);
        findDocumentHistoryType(unit).ifPresent(type -> historyService.createHistoryForDeletedLinkedEntity(
                oldDocumentHistoryDto, unit.getId(), type.getEntityType(), document.getId(),
                HistoryEntityType.UNIT_DOCUMENT, type.getDeleteAction()));
    }

    private Optional<DocumentHistoryType> findDocumentHistoryType(Unit unit) {
        if (UnitType.TRUCK.equals(unit.getType())) {
            return Optional.of(DocumentHistoryType.TRUCK);
        }
        if (UnitType.ATTACHMENT.equals(unit.getType())) {
            return Optional.of(DocumentHistoryType.ATTACHMENT);
        }
        return Optional.empty();
    }

    @RequiredArgsConstructor
    @Getter
    private enum DocumentHistoryType {

        TRUCK(HistoryEntityType.TRUCK, HistoryAction.CREATE_DOCUMENT_FOR_TRUCK,
                HistoryAction.DELETE_DOCUMENT_FOR_TRUCK),
        ATTACHMENT(HistoryEntityType.ATTACHMENT, HistoryAction.CREATE_DOCUMENT_FOR_ATTACHMENT,
                HistoryAction.DELETE_DOCUMENT_FOR_ATTACHMENT),
        ;

        private final HistoryEntityType entityType;
        private final HistoryAction createAction;
        private final HistoryAction deleteAction;
    }
}
