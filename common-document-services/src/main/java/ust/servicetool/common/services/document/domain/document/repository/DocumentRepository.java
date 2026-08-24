package ust.servicetool.common.services.document.domain.document.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ust.servicetool.common.services.document.domain.document.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {
}
