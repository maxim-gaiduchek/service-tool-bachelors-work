package ust.servicetool.service.chats.domain.document.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentAccessType;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.common.services.document.domain.document.service.DocumentService;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.FileUploadExceptionException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.utils.GenerationUtils;
import ust.servicetool.service.chats.domain.document.MessageDocument;
import ust.servicetool.service.chats.domain.document.constant.MessageDocumentConstants;
import ust.servicetool.service.chats.domain.document.dto.MessageDocumentDto;
import ust.servicetool.service.chats.domain.document.exception.code.MessageDocumentExceptionCode;
import ust.servicetool.service.chats.domain.document.mapper.MessageDocumentMapper;
import ust.servicetool.service.chats.domain.document.projection.MessageDocumentsCountProjection;
import ust.servicetool.service.chats.domain.document.repository.MessageDocumentRepository;
import ust.servicetool.service.chats.domain.document.service.MessageDocumentService;
import ust.servicetool.service.chats.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageType;
import ust.servicetool.service.chats.utils.TransactionUtils;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageDocumentServiceImpl implements MessageDocumentService {

    private static final String MESSAGE_DOCUMENT_PATH_TEMPLATE = "chats/%s/messages/%s/documents/%d/%s/%s";
    private static final String POSTER_PATH_TEMPLATE = "chats/%s/messages/%s/documents/%d/%s/posters/%s";
    private static final String MESSAGE_DOCUMENT_DESCRIPTION_TEMPLATE = "Document for message id=%s in chat id=%s";
    private static final String POSTER_DESCRIPTION_TEMPLATE = "Poster of document for message id=%s in chat id=%s";
    private static final String POSTER_FILE_NAME_TEMPLATE = "poster.%s";
    private static final String POSTER_FILE_NAME = "poster";

    private final MessageDocumentMapper messageDocumentMapper;
    private final FileStorageService fileStorageService;
    private final DocumentService documentService;
    private final MessageDocumentRepository messageDocumentRepository;
    private final ErrorParamMapper errorParamMapper;

    @Override
    public void checkDocumentsCreationPossibility(MessageType messageType, List<MessageDocumentDto> documents) {
        if (CollectionUtils.isEmpty(documents)) {
            return;
        }
        checkDocumentsCount(documents);
        documents.forEach(messageDocumentDto -> {
            var fileName = messageDocumentDto.getFileName();
            var contentType = normalizeContentType(messageDocumentDto);
            var documentType = resolveDocumentType(messageType, contentType);
            if (documentType == null) {
                throw new ValidationException(MessageDocumentExceptionCode.DOCUMENT_CONTENT_TYPE_IS_NOT_ALLOWED,
                        errorParamMapper.mapToParamDto(fileName), errorParamMapper.mapToParamDto(contentType),
                        errorParamMapper.mapToParamDto(messageType));
            }
            checkDocumentSize(fileName, messageDocumentDto.getSize(), fetchMaxSize(documentType));
            if (hasPoster(documentType, messageDocumentDto)) {
                checkDocumentSize(POSTER_FILE_NAME, messageDocumentDto.getPosterSize(),
                        MessageDocumentConstants.MAX_POSTER_SIZE);
                checkDocumentContentType(POSTER_FILE_NAME,
                        StringUtils.defaultString(messageDocumentDto.getPosterContentType()),
                        MessageDocumentConstants.POSTER_CONTENT_TYPES, messageType);
            }
        });
    }

    @Override
    public Optional<DocumentType> resolveMediaDocumentType(String contentType) {
        var normalizedContentType = StringUtils.lowerCase(StringUtils.trimToEmpty(contentType));
        if (MessageDocumentConstants.IMAGE_CONTENT_TYPES.contains(normalizedContentType)) {
            return Optional.of(DocumentType.IMAGE);
        }
        if (MessageDocumentConstants.VIDEO_CONTENT_TYPES.contains(normalizedContentType)) {
            return Optional.of(DocumentType.VIDEO);
        }
        return Optional.empty();
    }

    @Override
    public List<MessageDocument> buildUnprocessedMessageDocuments(Message message, Integer documentsCount) {
        return IntStream.range(0, documentsCount)
                .mapToObj(ignored -> messageDocumentMapper.build(message, null, false, null))
                .toList();
    }

    @Override
    @Transactional
    public List<MessageDocument> createUnprocessedMessageDocuments(Message message, List<MessageDocumentDto> documents) {
        if (CollectionUtils.isEmpty(documents)) {
            return List.of();
        }
        var messageDocuments = documents.stream()
                .map(messageDocumentDto -> buildMessageDocument(messageDocumentDto, message))
                .toList();
        return messageDocumentRepository.saveAll(messageDocuments);
    }

    @Override
    public List<MessageDocument> uploadDocument(Message message, MultipartFile file) {
        var document = loadFile(file, message);
        var messageDocuments = message.getDocuments();
        messageDocuments.stream()
                .filter(messageDocument -> !messageDocument.getProcessed())
                .min(Comparator.comparing(BaseEntity::getCreatedAt))
                .ifPresent(messageDocument -> {
                    messageDocument.setDocument(document);
                    messageDocument.setProcessed(true);
                });
        return messageDocuments;
    }

    @Override
    @Transactional(readOnly = true)
    public void completeDocumentUpload(Message message, Long documentId, List<DocumentUploadPartDto> parts) {
        var messageDocument = findByDocumentId(message, documentId)
                .orElseThrow(() -> new EntityNotFoundException(MessageDocumentExceptionCode.DOCUMENT_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(documentId), errorParamMapper.mapToParamDto(message.getId())));
        if (messageDocument.getProcessed()) {
            throw new StateConflictException(MessageDocumentExceptionCode.DOCUMENT_IS_ALREADY_UPLOADED,
                    errorParamMapper.mapToParamDto(documentId));
        }
        var document = messageDocument.getDocument();
        if (StringUtils.isBlank(document.getS3UploadId())) {
            throw new StateConflictException(MessageDocumentExceptionCode.DOCUMENT_IS_NOT_UPLOADED_IN_PARTS,
                    errorParamMapper.mapToParamDto(documentId));
        }
        fileStorageService.completeMultipartUpload(document, parts);
    }

    @Override
    public Optional<MessageDocument> findByDocumentId(Message message, Long documentId) {
        return message.getDocuments().stream()
                .filter(messageDocument -> messageDocument.getDocument() != null)
                .filter(messageDocument -> Objects.equals(messageDocument.getDocument().getId(), documentId))
                .findAny();
    }

    @Override
    public boolean markUploaded(MessageDocument messageDocument, long uploadedSize) {
        var document = messageDocument.getDocument();
        if (uploadedSize > fetchMaxSize(document.getDocumentType())) {
            log.warn("Uploaded message document exceeds the maximum size and is deleted: documentId={}, size={}",
                    document.getId(), uploadedSize);
            var objectName = document.getS3ObjectName();
            TransactionUtils.runAfterCommit(() -> fileStorageService.delete(objectName));
            return false;
        }
        document.setSize(uploadedSize);
        document.setS3UploadId(null);
        messageDocument.setProcessed(true);
        return true;
    }

    @Override
    public void deleteMessageDocuments(Message message) {
        var documents = message.getDocuments().stream()
                .map(MessageDocument::getDocument)
                .filter(Objects::nonNull)
                .toList();
        var objectNames = documents.stream()
                .flatMap(document -> Stream.of(document, document.getPoster()))
                .filter(Objects::nonNull)
                .map(Document::getS3ObjectName)
                .filter(Objects::nonNull)
                .toList();
        var multipartUploads = documents.stream()
                .filter(document -> StringUtils.isNotBlank(document.getS3UploadId()))
                .collect(Collectors.toMap(Document::getS3ObjectName, Document::getS3UploadId));
        TransactionUtils.runAfterCommit(() -> {
            multipartUploads.forEach(fileStorageService::abortMultipartUpload);
            objectNames.forEach(fileStorageService::delete);
        });
    }

    @Override
    public List<MessageDocument> findAllByMessageIds(Collection<UUID> messageIds) {
        if (CollectionUtils.isEmpty(messageIds)) {
            return List.of();
        }
        return messageDocumentRepository.findAllByMessageIds(messageIds);
    }

    @Override
    public Map<UUID, Integer> countByMessageIds(Collection<UUID> messageIds) {
        if (CollectionUtils.isEmpty(messageIds)) {
            return Map.of();
        }
        return messageDocumentRepository.countByMessageIds(messageIds).stream()
                .collect(Collectors.toMap(MessageDocumentsCountProjection::getMessageId,
                        projection -> projection.getDocumentsCount().intValue()));
    }

    private void checkDocumentsCount(List<MessageDocumentDto> documents) {
        if (documents.size() > MessageDocumentConstants.MAX_MESSAGE_DOCUMENTS) {
            throw new ValidationException(MessageDocumentExceptionCode.TOO_MANY_DOCUMENTS,
                    errorParamMapper.mapToParamDto(MessageDocumentConstants.MAX_MESSAGE_DOCUMENTS));
        }
    }

    private void checkDocumentSize(String fileName, Long size, long maxSize) {
        if (size != null && size > maxSize) {
            throw new ValidationException(MessageDocumentExceptionCode.DOCUMENT_IS_TOO_LARGE,
                    errorParamMapper.mapToParamDto(fileName), errorParamMapper.mapToParamDto(maxSize));
        }
    }

    private void checkDocumentContentType(String fileName, String contentType, Set<String> allowedContentTypes,
                                          MessageType messageType) {
        if (contentType != null && allowedContentTypes != null && !allowedContentTypes.contains(contentType)) {
            throw new ValidationException(MessageDocumentExceptionCode.DOCUMENT_CONTENT_TYPE_IS_NOT_ALLOWED,
                    errorParamMapper.mapToParamDto(fileName), errorParamMapper.mapToParamDto(contentType),
                    errorParamMapper.mapToParamDto(messageType));
        }
    }

    private MessageDocument buildMessageDocument(MessageDocumentDto messageDocumentDto, Message message) {
        var chat = message.getChat();
        var fileName = messageDocumentDto.getFileName();
        var description = MESSAGE_DOCUMENT_DESCRIPTION_TEMPLATE.formatted(message.getId(), chat.getId());
        var contentType = normalizeContentType(messageDocumentDto);
        var type = resolveDocumentType(message.getType(), contentType);
        var document = buildDocument(fileName, messageDocumentDto.getSize(), description, null, type,
                messageDocumentDto.getWidth(), messageDocumentDto.getHeight());
        document.setContentType(contentType);
        if (DocumentType.VIDEO.equals(type)) {
            document.setDuration(messageDocumentDto.getDuration());
        }
        var savedDocument = documentService.save(document);
        var folderName = GenerationUtils.generateRandomFolderName();
        var objectName = MESSAGE_DOCUMENT_PATH_TEMPLATE.formatted(chat.getId(), message.getId(), savedDocument.getId(),
                folderName, fileName);
        savedDocument.setS3ObjectName(objectName);
        if (hasPoster(type, messageDocumentDto)) {
            savedDocument.setPoster(buildPoster(messageDocumentDto, message, savedDocument.getId(), folderName));
        }
        if (Boolean.TRUE.equals(messageDocumentDto.getUploadInParts())
            && fileStorageService.requiresMultipartUpload(savedDocument.getSize())) {
            savedDocument.setS3UploadId(fileStorageService.startMultipartUpload(savedDocument));
        }
        var temporaryId = messageDocumentDto.getTemporaryId();
        return messageDocumentMapper.build(message, savedDocument, false, temporaryId);
    }

    private Document buildPoster(MessageDocumentDto messageDocumentDto, Message message, Long documentId,
                                 String folderName) {
        var chat = message.getChat();
        var contentType = messageDocumentDto.getPosterContentType();
        var fileName = POSTER_FILE_NAME_TEMPLATE.formatted(StringUtils.substringAfter(contentType, "/"));
        var description = POSTER_DESCRIPTION_TEMPLATE.formatted(message.getId(), chat.getId());
        var objectName = POSTER_PATH_TEMPLATE.formatted(chat.getId(), message.getId(), documentId,
                folderName, fileName);
        var poster = buildDocument(fileName, messageDocumentDto.getPosterSize(), description, objectName,
                DocumentType.IMAGE, messageDocumentDto.getWidth(), messageDocumentDto.getHeight());
        poster.setContentType(contentType);
        return poster;
    }

    private Document loadFile(MultipartFile file, Message message) {
        try {
            var chat = message.getChat();
            var fileName = file.getOriginalFilename();
            var path = MESSAGE_DOCUMENT_PATH_TEMPLATE.formatted(chat.getId(), message.getId(), -1, // special for deprecated documents
                    GenerationUtils.generateRandomFolderName(), fileName);
            var type = Optional.ofNullable(resolveDocumentType(message.getType(),
                    StringUtils.lowerCase(file.getContentType()))).orElse(DocumentType.FILE);
            var size = file.getSize();
            var objectName = fileStorageService.upload(file.getInputStream(), size, file.getContentType(), type, path);
            var description = MESSAGE_DOCUMENT_DESCRIPTION_TEMPLATE.formatted(message.getId(), chat.getId());
            var document = buildDocument(fileName, size, description, objectName, type, null, null);
            document.setContentType(file.getContentType());
            enrichWithDimensions(document, file);
            return document;
        } catch (Exception e) {
            log.error("Error occurred while uploading message document file", e);
            throw new FileUploadExceptionException(MessageDocumentExceptionCode.FILE_UPLOAD_ERROR);
        }
    }

    private Document buildDocument(String fileName, long size, String description, String objectName,
                                   DocumentType type, Integer width, Integer height) {
        return Document.builder()
                .name(fileName)
                .fileName(fileName)
                .size(size)
                .description(description)
                .s3ObjectName(objectName)
                .documentType(type)
                .accessType(DocumentAccessType.PUBLIC_DOWNLOAD)
                .width(width)
                .height(height)
                .build();
    }

    private boolean hasPoster(DocumentType documentType, MessageDocumentDto messageDocumentDto) {
        return DocumentType.VIDEO.equals(documentType) && messageDocumentDto.getPosterSize() != null;
    }

    private String normalizeContentType(MessageDocumentDto messageDocumentDto) {
        var contentType = StringUtils.trimToNull(messageDocumentDto.getContentType());
        return contentType == null ? null : contentType.toLowerCase();
    }

    private long fetchMaxSize(DocumentType documentType) {
        return switch (documentType) {
            case IMAGE -> MessageDocumentConstants.MAX_IMAGE_SIZE;
            case VIDEO -> MessageDocumentConstants.MAX_VIDEO_SIZE;
            case FILE -> MessageDocumentConstants.MAX_FILE_SIZE;
        };
    }

    private DocumentType resolveDocumentType(MessageType messageType, String contentType) {
        if (!MessageType.MEDIA.equals(messageType)) {
            return DocumentType.FILE;
        }
        return resolveMediaDocumentType(contentType).orElse(null);
    }

    private void enrichWithDimensions(Document document, MultipartFile file) throws IOException {
        if (!DocumentType.IMAGE.equals(document.getDocumentType())) {
            return;
        }
        var bufferedImage = ImageIO.read(file.getInputStream());
        if (bufferedImage == null) {
            return;
        }
        var width = bufferedImage.getWidth();
        var height = bufferedImage.getHeight();
        document.setWidth(width);
        document.setHeight(height);
    }
}
