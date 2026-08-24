package ust.servicetool.service.chats.domain.document.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ust.servicetool.service.chats.domain.document.MessageDocument;

public interface MessageDocumentRepository extends JpaRepository<MessageDocument, Long> {
}
