package ust.servicetool.service.root.domain.unit.attachment.service;

import org.springframework.data.domain.Page;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentDto;
import ust.servicetool.service.root.domain.unit.attachment.filter.AttachmentFilter;

import java.util.List;
import java.util.Optional;

public interface AttachmentService {

    Optional<Attachment> findById(Long id);

    Attachment getByIdOrThrow(Long id);

    Page<Attachment> findAll(AttachmentFilter filter);

    List<Attachment> findAllByIds(Iterable<Long> ids);

    List<Attachment> getAllByIdsOrThrow(Iterable<Long> ids);

    Attachment create(AttachmentDto attachmentDto);

    Attachment update(Long id, AttachmentDto attachmentDto);

    void delete(Long id);
}
