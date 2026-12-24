package ust.servicetool.service.root.domain.unit.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentAccessType;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.FileUploadExceptionException;
import ust.servicetool.common.services.exception.ValidationException;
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
import ust.servicetool.service.root.domain.unit.dto.UnitDocumentHistoryDto;
import ust.servicetool.service.root.domain.unit.repository.UnitDocumentRepository;
import ust.servicetool.service.root.domain.unit.service.UnitService;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnitDocumentServiceImplTest {

    @Mock
    private UnitDocumentRepository unitDocumentRepository;

    @Mock
    private UnitDocumentMapper unitDocumentMapper;

    @Mock
    private UnitService unitService;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private ErrorParamMapper errorParamMapper;

    @Mock
    private HistoryService historyService;

    @InjectMocks
    private UnitDocumentServiceImpl unitDocumentService;

    @Test
    void findById_shouldReturnUnitDocument_whenExists() {
        var unitDocument = UnitDocument.builder().id(1L).build();
        when(unitDocumentRepository.findById(1L)).thenReturn(Optional.of(unitDocument));

        var result = unitDocumentService.findById(1L);

        assertThat(result).isPresent().contains(unitDocument);
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenDoesNotExist() {
        var id = 1L;
        when(unitDocumentRepository.findById(id)).thenReturn(Optional.empty());
        when(errorParamMapper.mapToParamDto(id)).thenReturn(null);

        assertThatThrownBy(() -> unitDocumentService.getByIdOrThrow(id))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAllByUnitId_shouldReturnAllUnitDocuments() {
        var unit = Unit.builder()
                .documents(new ArrayList<>())
                .build();
        var firstDocument = UnitDocument.builder().id(1L).build();
        var secondDocument = UnitDocument.builder().id(2L).build();
        unit.getDocuments().add(firstDocument);
        unit.getDocuments().add(secondDocument);

        when(unitService.getByIdOrThrow(10L)).thenReturn(unit);

        var result = unitDocumentService.findAllByUnitId(10L);

        assertThat(result)
                .hasSize(2)
                .containsExactly(firstDocument, secondDocument);
    }

    @Test
    void findAllWithLinksByUnitId_shouldReturnDtosAndGenerateLinkOnlyForDocumentType() {
        var document = Document.builder()
                .s3ObjectName("path/to/file.pdf")
                .build();

        var documentEntity = UnitDocument.builder()
                .id(1L)
                .type(UnitDocumentType.DOCUMENT)
                .document(document)
                .build();

        var linkEntity = UnitDocument.builder()
                .id(2L)
                .type(UnitDocumentType.LINK)
                .link("https://example.com")
                .build();

        var unit = Unit.builder()
                .documents(new ArrayList<>(List.of(documentEntity, linkEntity)))
                .build();

        var documentDto = UnitDocumentDto.builder()
                .id(1L)
                .type(UnitDocumentType.DOCUMENT)
                .build();

        var linkDto = UnitDocumentDto.builder()
                .id(2L)
                .type(UnitDocumentType.LINK)
                .link("https://example.com")
                .build();

        when(unitService.getByIdOrThrow(10L)).thenReturn(unit);
        when(unitDocumentMapper.toDto(documentEntity)).thenReturn(documentDto);
        when(unitDocumentMapper.toDto(linkEntity)).thenReturn(linkDto);
        when(fileStorageService.getLink("path/to/file.pdf")).thenReturn("generated-link");

        var result = unitDocumentService.findAllWithLinksByUnitId(10L);

        assertThat(result).hasSize(2);

        assertThat(result.get(0).getType()).isEqualTo(UnitDocumentType.DOCUMENT);
        assertThat(result.get(0).getLink()).isEqualTo("generated-link");

        assertThat(result.get(1).getType()).isEqualTo(UnitDocumentType.LINK);
        assertThat(result.get(1).getLink()).isEqualTo("https://example.com");

        verify(fileStorageService).getLink("path/to/file.pdf");
        verify(fileStorageService, times(1)).getLink(anyString());
    }

    @Test
    void create_shouldThrowValidationException_whenFileAndLinkAreNull() {
        var dto = UnitDocumentDto.builder()
                .name("Test")
                .description("Test description")
                .link(null)
                .build();

        assertThatThrownBy(() -> unitDocumentService.create(1L, null, dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void create_shouldCreateLinkDocument_whenFileIsNullAndLinkProvided() {
        var dto = UnitDocumentDto.builder()
                .name("Manual link")
                .description("Link description")
                .link("https://example.com/manual")
                .build();

        var mappedEntity = UnitDocument.builder()
                .id(100L)
                .name(dto.getName())
                .description(dto.getDescription())
                .link(dto.getLink())
                .build();

        var unit = Unit.builder()
                .id(1L)
                .documents(new ArrayList<>())
                .build();

        when(unitService.getByIdOrThrow(1L)).thenReturn(unit);
        when(unitDocumentMapper.toEntity(dto)).thenReturn(mappedEntity);
        when(unitDocumentRepository.save(mappedEntity)).thenReturn(mappedEntity);

        var result = unitDocumentService.create(1L, null, dto);

        assertThat(result).isEqualTo(mappedEntity);
        assertThat(mappedEntity.getType()).isEqualTo(UnitDocumentType.LINK);
        assertThat(mappedEntity.getDocument()).isNull();
        assertThat(mappedEntity.getLink()).isEqualTo("https://example.com/manual");
        assertThat(mappedEntity.getUnit()).isEqualTo(unit);
        assertThat(unit.getDocuments()).contains(mappedEntity);

        verify(fileStorageService, never()).upload(any(), anyLong(), anyString(), eq(DocumentType.FILE), anyString());
        verifyNoInteractions(historyService);
    }

    @Test
    void create_shouldCreateDocument_whenFileProvided() {
        var dto = UnitDocumentDto.builder()
                .name("Manual document")
                .description("Document description")
                .link("should-be-cleared")
                .build();

        var mappedEntity = UnitDocument.builder()
                .id(100L)
                .name(dto.getName())
                .description(dto.getDescription())
                .link(dto.getLink())
                .build();

        var unit = Unit.builder()
                .id(1L)
                .type(UnitType.TRUCK)
                .documents(new ArrayList<>())
                .build();

        var file = new MockMultipartFile(
                "file",
                "manual.pdf",
                "application/pdf",
                "test-content".getBytes()
        );
        var historyDto = UnitDocumentHistoryDto.builder()
                .id(100L)
                .build();

        when(unitService.getByIdOrThrow(1L)).thenReturn(unit);
        when(unitDocumentMapper.toEntity(dto)).thenReturn(mappedEntity);
        when(fileStorageService.upload(any(InputStream.class), anyLong(), eq("application/pdf"),
                eq(DocumentType.FILE), contains("manual.pdf")))
                .thenReturn("stored/object/name/manual.pdf");
        when(unitDocumentRepository.save(mappedEntity)).thenReturn(mappedEntity);
        when(unitDocumentMapper.toHistoryDto(mappedEntity)).thenReturn(historyDto);

        var result = unitDocumentService.create(1L, file, dto);

        assertThat(result).isEqualTo(mappedEntity);
        assertThat(mappedEntity.getType()).isEqualTo(UnitDocumentType.DOCUMENT);
        assertThat(mappedEntity.getLink()).isNull();
        assertThat(mappedEntity.getDocument()).isNotNull();
        assertThat(mappedEntity.getUnit()).isEqualTo(unit);
        assertThat(unit.getDocuments()).contains(mappedEntity);

        var document = mappedEntity.getDocument();
        assertThat(document.getName()).isEqualTo("manual.pdf");
        assertThat(document.getFileName()).isEqualTo("manual.pdf");
        assertThat(document.getSize()).isEqualTo(file.getSize());
        assertThat(document.getS3ObjectName()).isEqualTo("stored/object/name/manual.pdf");
        assertThat(document.getDocumentType()).isEqualTo(DocumentType.FILE);
        assertThat(document.getAccessType()).isEqualTo(DocumentAccessType.PUBLIC_DOWNLOAD);
        assertThat(document.getDescription()).contains("unit id=1");

        verify(fileStorageService).upload(any(InputStream.class), anyLong(), eq("application/pdf"),
                eq(DocumentType.FILE), contains("manual.pdf"));
        verify(historyService).createHistoryForNewLinkedEntity(historyDto, 1L, HistoryEntityType.TRUCK, 100L,
                HistoryEntityType.UNIT_DOCUMENT, HistoryAction.CREATE_DOCUMENT_FOR_TRUCK);
    }

    @Test
    void create_shouldThrowFileUploadException_whenFileUploadFails() throws Exception {
        var dto = UnitDocumentDto.builder()
                .name("Manual document")
                .description("Document description")
                .build();

        var mappedEntity = UnitDocument.builder()
                .id(100L)
                .name(dto.getName())
                .description(dto.getDescription())
                .build();

        var unit = Unit.builder()
                .id(1L)
                .type(UnitType.TRUCK)
                .documents(new ArrayList<>())
                .build();

        var file = mock(org.springframework.web.multipart.MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("manual.pdf");
        when(file.getSize()).thenReturn(10L);
        when(file.getInputStream()).thenThrow(new IOException("boom"));

        when(unitService.getByIdOrThrow(1L)).thenReturn(unit);
        when(unitDocumentMapper.toEntity(dto)).thenReturn(mappedEntity);

        assertThatThrownBy(() -> unitDocumentService.create(1L, file, dto))
                .isInstanceOf(FileUploadExceptionException.class);
    }

    @Test
    void delete_shouldDeleteUnitDocumentAndWriteHistory_whenExists() {
        var unit = Unit.builder()
                .id(10L)
                .type(UnitType.ATTACHMENT)
                .build();
        var unitDocument = UnitDocument.builder().id(1L).unit(unit).build();
        var historyDto = UnitDocumentHistoryDto.builder().id(1L).build();
        when(unitDocumentRepository.findById(1L)).thenReturn(Optional.of(unitDocument));
        when(unitDocumentMapper.toHistoryDto(unitDocument)).thenReturn(historyDto);

        unitDocumentService.delete(1L);

        verify(unitDocumentRepository).delete(unitDocument);
        verify(historyService).createHistoryForDeletedLinkedEntity(historyDto, 10L, HistoryEntityType.ATTACHMENT, 1L,
                HistoryEntityType.UNIT_DOCUMENT, HistoryAction.DELETE_DOCUMENT_FOR_ATTACHMENT);
    }
}
