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
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitDocument;
import ust.servicetool.service.root.domain.unit.UnitDocumentMapper;
import ust.servicetool.service.root.domain.unit.UnitDocumentType;
import ust.servicetool.service.root.domain.unit.dto.UnitDocumentDto;
import ust.servicetool.service.root.domain.unit.exception.code.UnitDocumentExceptionCode;
import ust.servicetool.service.root.domain.unit.repository.UnitDocumentRepository;
import ust.servicetool.service.root.domain.unit.service.UnitDocumentService;
import ust.servicetool.service.root.domain.unit.service.UnitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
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
        unit.getDocuments().add(unitDocument);
        var savedUnit = unitService.save(unit);
        return savedUnit.getDocuments().stream()
                .filter(document -> Objects.equals(document.getId(), unitDocument.getId()))
                .findFirst()
                .orElse(null);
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
            var objectName = fileStorageService.upload(file.getInputStream(), file.getContentType(),
                    DocumentType.DOCUMENT, path);
            return buildDocument(fileName, size, description, objectName);
        } catch (Exception e) {
            log.error("Error occurred while uploading unit document file", e);
            throw new FileUploadExceptionException(UnitDocumentExceptionCode.FILE_UPLOAD_ERROR);
        }
    }

    private Document buildDocument(String fileName, long size, String description, String objectName) {
        return Document.builder()
                .name(fileName)
                .fileName(fileName)
                .size(size)
                .description(description)
                .s3ObjectName(objectName)
                .documentType(DocumentType.DOCUMENT)
                .accessType(DocumentAccessType.PUBLIC_DOWNLOAD)
                .build();
    }

    @Override
    public void delete(Long unitDocumentId) {
        var document = getByIdOrThrow(unitDocumentId);
        unitDocumentRepository.delete(document);
    }
}
