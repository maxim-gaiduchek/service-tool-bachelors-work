package ust.servicetool.service.chats.domain.document.service;

import org.springframework.web.multipart.MultipartFile;
import ust.servicetool.service.chats.domain.document.MessageDocument;
import ust.servicetool.service.chats.domain.document.dto.MessageDocumentDto;
import ust.servicetool.service.chats.domain.message.Message;

import java.util.List;

public interface MessageDocumentService {

    List<MessageDocument> buildUnprocessedMessageDocuments(Message message, Integer documentsCount);

    List<MessageDocument> createUnprocessedMessageDocuments(Message message, List<MessageDocumentDto> documents);

    List<MessageDocument> uploadDocument(Message message, MultipartFile file);

    void deleteMessageDocuments(Message message);
}
