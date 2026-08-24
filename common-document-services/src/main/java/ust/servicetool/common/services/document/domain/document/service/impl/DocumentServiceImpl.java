package ust.servicetool.common.services.document.domain.document.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.repository.DocumentRepository;
import ust.servicetool.common.services.document.domain.document.service.DocumentService;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;

    @Override
    public Document save(Document document) {
        return documentRepository.save(document);
    }
}
