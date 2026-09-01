package ust.servicetool.service.chats.domain.document.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentAccessType;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.document.service.DocumentService;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.FileUploadExceptionException;
import ust.servicetool.common.services.utils.GenerationUtils;
import ust.servicetool.service.chats.domain.document.MessageDocument;
import ust.servicetool.service.chats.domain.document.dto.MessageDocumentDto;
import ust.servicetool.service.chats.domain.document.exception.code.MessageDocumentExceptionCode;
import ust.servicetool.service.chats.domain.document.mapper.MessageDocumentMapper;
import ust.servicetool.service.chats.domain.document.repository.MessageDocumentRepository;
import ust.servicetool.service.chats.domain.document.service.MessageDocumentService;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageType;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageDocumentServiceImpl implements MessageDocumentService {

    private static final String MESSAGE_DOCUMENT_PATH_TEMPLATE = "chats/%s/messages/%s/documents/%d/%s/%s";
    private static final String MESSAGE_DOCUMENT_DESCRIPTION_TEMPLATE = "Document for message id=%s in chat id=%s";

    private final MessageDocumentMapper messageDocumentMapper;
    private final FileStorageService fileStorageService;
    private final DocumentService documentService;
    private final MessageDocumentRepository messageDocumentRepository;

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
    public void deleteMessageDocuments(Message message) {
        message.getDocuments().stream()
                .map(MessageDocument::getDocument)
                .forEach(document -> fileStorageService.delete(document.getS3ObjectName()));
    }

    private MessageDocument buildMessageDocument(MessageDocumentDto messageDocumentDto, Message message) {
        var chat = message.getChat();
        var fileName = messageDocumentDto.getFileName();
        var description = MESSAGE_DOCUMENT_DESCRIPTION_TEMPLATE.formatted(message.getId(), chat.getId());
        var size = messageDocumentDto.getSize();
        var width = messageDocumentDto.getWidth();
        var height = messageDocumentDto.getHeight();
        var type = fetchDocumentType(message);
        var document = buildDocument(fileName, size, description, null, type, width, height);
        var savedDocument = documentService.save(document);
        var objectName = MESSAGE_DOCUMENT_PATH_TEMPLATE.formatted(chat.getId(), message.getId(), savedDocument.getId(),
                GenerationUtils.generateRandomFolderName(), fileName);
        savedDocument.setS3ObjectName(objectName);
        var temporaryId = messageDocumentDto.getTemporaryId();
        return messageDocumentMapper.build(message, savedDocument, false, temporaryId);
    }

    private Document loadFile(MultipartFile file, Message message) {
        try {
            var chat = message.getChat();
            var fileName = file.getOriginalFilename();
            var path = MESSAGE_DOCUMENT_PATH_TEMPLATE.formatted(chat.getId(), message.getId(), -1, // special for deprecated documents
                    GenerationUtils.generateRandomFolderName(), fileName);
            var type = fetchDocumentType(message);
            var objectName = fileStorageService.upload(file.getInputStream(), file.getContentType(), type, path);
            var description = MESSAGE_DOCUMENT_DESCRIPTION_TEMPLATE.formatted(message.getId(), chat.getId());
            var size = file.getSize();
            var document = buildDocument(fileName, size, description, objectName, type, null, null);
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

    private DocumentType fetchDocumentType(Message message) {
        if (MessageType.IMAGE.equals(message.getType())) {
            return DocumentType.IMAGE;
        }
        return DocumentType.DOCUMENT;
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
