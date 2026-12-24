package ust.servicetool.service.chats.domain.document.service;

import org.springframework.web.multipart.MultipartFile;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.service.chats.domain.document.MessageDocument;
import ust.servicetool.service.chats.domain.document.dto.MessageDocumentDto;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageType;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface MessageDocumentService {

    void checkDocumentsCreationPossibility(MessageType messageType, List<MessageDocumentDto> documents);

    Optional<DocumentType> resolveMediaDocumentType(String contentType);

    List<MessageDocument> buildUnprocessedMessageDocuments(Message message, Integer documentsCount);

    List<MessageDocument> createUnprocessedMessageDocuments(Message message, List<MessageDocumentDto> documents);

    List<MessageDocument> uploadDocument(Message message, MultipartFile file);

    void completeDocumentUpload(Message message, Long documentId, List<DocumentUploadPartDto> parts);

    Optional<MessageDocument> findByDocumentId(Message message, Long documentId);

    boolean markUploaded(MessageDocument messageDocument, long uploadedSize);

    void deleteMessageDocuments(Message message);

    List<MessageDocument> findAllByMessageIds(Collection<UUID> messageIds);

    Map<UUID, Integer> countByMessageIds(Collection<UUID> messageIds);
}
