package ust.servicetool.service.root.controller.unit;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.service.root.domain.unit.UnitDocumentMapper;
import ust.servicetool.service.root.domain.unit.dto.UnitDocumentDto;
import ust.servicetool.service.root.domain.unit.service.UnitDocumentService;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/units")
@RequiredArgsConstructor
public class UnitDocumentController {

    private final UnitDocumentService unitDocumentService;
    private final UnitDocumentMapper unitDocumentMapper;

    @GetMapping("/{unitId}/documents")
    @PreAuthorize("@accessService.hasAccessToUnit(#unitId)")
    public List<UnitDocumentDto> findAllByUnitId(@PathVariable Long unitId) {
        return unitDocumentService.findAllWithLinksByUnitId(unitId);
    }

    @PostMapping(value = "/{unitId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RolesAllowed({"ADMIN", "SERVICE_COORDINATOR"})
    @PreAuthorize("@accessService.hasAccessToUnit(#unitId)")
    public UnitDocumentDto create(@PathVariable Long unitId,
                                  @RequestPart(value = "file", required = false) MultipartFile file,
                                  @RequestPart("dto") @Validated(CreateGroup.class) UnitDocumentDto unitDocumentDto) {
        var document = unitDocumentService.create(unitId, file, unitDocumentDto);
        return unitDocumentMapper.toDto(document);
    }

    @DeleteMapping("/documents/{id}")
    @RolesAllowed({"ADMIN", "SERVICE_COORDINATOR"})
    @PreAuthorize("@accessService.hasAccessToUnitDocument(#id)")
    public void delete(@PathVariable Long id) {
        unitDocumentService.delete(id);
    }
}
