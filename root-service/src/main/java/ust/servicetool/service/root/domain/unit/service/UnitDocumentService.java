package ust.servicetool.service.root.domain.unit.service;

import ust.servicetool.service.root.domain.unit.UnitDocument;
import ust.servicetool.service.root.domain.unit.dto.UnitDocumentDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface UnitDocumentService {

    Optional<UnitDocument> findById(Long id);

    UnitDocument getByIdOrThrow(Long id);

    List<UnitDocument> findAllByUnitId(Long id);

    List<UnitDocumentDto> findAllWithLinksByUnitId(Long id);

    UnitDocument create(Long unitId, MultipartFile file, UnitDocumentDto unitDocumentDto);

    void delete(Long unitDocumentId);
}
